-- =====================================================================
-- Barakat — начальная схема (Supabase / Postgres 15+)
-- Принципы:
--   1. Остаток = сумма движений (stock_moves). Отдельного поля «остаток» нет.
--   2. Любая операция пишется ТОЛЬКО через RPC-функции (security definer),
--      которые в одной транзакции создают операцию, строки и движения склада.
--      Прямой insert/update/delete в operations, operation_lines, stock_moves закрыт.
--   3. Права — через RLS. Работник физически не получает из базы себестоимость,
--      закупочные цены, расходы и прибыль.
--   4. Исправление и удаление не стирают историю: журнал change_log.
--   5. Количества храним в базовой единице позиции (шт, г, мл), деньги в сомах.
-- =====================================================================

-- pgcrypto (bcrypt для PIN) — в схеме extensions, как в Supabase. Вызовы — с префиксом extensions.,
-- потому что функции работают с search_path = public.
create schema if not exists extensions;
create extension if not exists pgcrypto with schema extensions;

-- ---------------------------------------------------------------------
-- Перечисления
-- ---------------------------------------------------------------------
create type business_type   as enum ('production', 'service', 'trade');
create type member_role     as enum ('owner', 'worker');
create type item_kind       as enum ('goods', 'raw', 'product', 'service');
create type base_unit       as enum ('pcs', 'g', 'ml');
create type op_type         as enum ('receipt', 'sale', 'production', 'service', 'writeoff', 'inventory');
create type payment_mode    as enum ('paid', 'credit', 'partial');
create type price_type      as enum ('retail', 'wholesale');
create type writeoff_reason as enum ('defect', 'spoiled', 'lost', 'other');
create type pay_period      as enum ('daily', 'monthly');
create type expense_period  as enum ('once', 'monthly');
create type app_lang        as enum ('uz_cyrl', 'uz_latn', 'ru');

-- ---------------------------------------------------------------------
-- Профиль пользователя (хозяин или работник; 1:1 с auth.users)
-- ---------------------------------------------------------------------
create table profiles (
  user_id    uuid primary key references auth.users(id) on delete cascade,
  full_name  text,
  lang       app_lang not null default 'uz_cyrl',
  created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------
-- Бизнес и участники
-- ---------------------------------------------------------------------
create table businesses (
  id          uuid primary key default gen_random_uuid(),
  name        text not null check (length(trim(name)) between 1 and 80),
  city        text,
  type        business_type not null,
  currency    text not null default 'KGS',
  timezone    text not null default 'Asia/Bishkek',
  created_by  uuid not null references auth.users(id),
  created_at  timestamptz not null default now()
);

create table members (
  id             uuid primary key default gen_random_uuid(),
  business_id    uuid not null references businesses(id) on delete cascade,
  user_id        uuid references auth.users(id) on delete set null, -- null, пока приглашение не принято
  role           member_role not null,
  display_name   text not null,
  job_title      text,                       -- «пекарь», «продавец»
  salary_amount  numeric(14,2) check (salary_amount >= 0),
  salary_period  pay_period,
  is_active      boolean not null default true,
  joined_at      timestamptz,
  last_seen_at   timestamptz,
  login_code     char(6) unique,             -- личный код работника: первый вход за 24 ч, дальше — постоянный
  pin_hash       text,                       -- bcrypt; задаётся при первом входе
  pin_failed     int not null default 0,
  pin_locked_until timestamptz,
  created_at     timestamptz not null default now(),
  unique (business_id, user_id),
  check ((salary_amount is null) = (salary_period is null))
);
create index on members (user_id);

-- Приглашения работников: код хранится в members.login_code (см. create_invite / worker_login).
-- Пока работник ни разу не вошёл, код действует 24 часа (invite_expires_at).
alter table members add column invite_expires_at timestamptz;

-- ---------------------------------------------------------------------
-- Позиции, цены, рецепты
-- ---------------------------------------------------------------------
create table items (
  id                  uuid primary key default gen_random_uuid(),
  business_id         uuid not null references businesses(id) on delete cascade,
  name                text not null,
  kind                item_kind not null,
  category            text,
  base_unit           base_unit not null default 'pcs',      -- в чём храним остаток
  purchase_unit_name  text,                                   -- «мешок», «коробка», «канистра»
  purchase_unit_size  numeric(16,3) check (purchase_unit_size > 0), -- сколько базовых единиц в 1 закупочной (мешок 100 кг = 100000 г)
  sale_unit_name      text,                                   -- «шт», «кг», «л»
  sale_unit_size      numeric(16,3) not null default 1 check (sale_unit_size > 0), -- базовых единиц в 1 продажной (кг = 1000 г)
  retail_price        numeric(14,2) check (retail_price >= 0),     -- за 1 продажную единицу
  wholesale_price     numeric(14,2) check (wholesale_price >= 0),  -- за 1 продажную единицу
  min_stock           numeric(16,3),                               -- в базовых единицах; ниже — предупреждение
  recipe_yield        numeric(16,3) not null default 1 check (recipe_yield > 0), -- рецепт описан на столько базовых единиц продукции
  is_archived         boolean not null default false,
  created_at          timestamptz not null default now(),
  updated_at          timestamptz not null default now()
);
create index on items (business_id) where not is_archived;

-- Закупочная цена — только хозяину (отдельная таблица = отдельная политика RLS)
create table item_costs (
  item_id              uuid primary key references items(id) on delete cascade,
  business_id          uuid not null references businesses(id) on delete cascade,
  last_purchase_price  numeric(14,2),   -- за 1 закупочную единицу
  updated_at           timestamptz not null default now()
);

create table recipe_lines (
  id           uuid primary key default gen_random_uuid(),
  business_id  uuid not null references businesses(id) on delete cascade,
  item_id      uuid not null references items(id) on delete cascade,    -- продукция или услуга
  component_id uuid not null references items(id) on delete restrict,   -- сырьё / материал
  qty          numeric(16,3) not null check (qty > 0),                  -- в базовых единицах компонента на items.recipe_yield продукции
  note         text,                                                    -- «марку выбирает мастер»
  unique (item_id, component_id),
  check (item_id <> component_id)
);

-- ---------------------------------------------------------------------
-- Клиенты (для продажи в долг)
-- ---------------------------------------------------------------------
create table clients (
  id          uuid primary key default gen_random_uuid(),
  business_id uuid not null references businesses(id) on delete cascade,
  name        text not null,
  phone       text,
  note        text,
  created_by  uuid references members(id),
  created_at  timestamptz not null default now()
);
create index on clients (business_id);

-- ---------------------------------------------------------------------
-- Операции и движения склада
-- ---------------------------------------------------------------------
create table operations (
  id               uuid primary key default gen_random_uuid(),
  business_id      uuid not null references businesses(id) on delete cascade,
  type             op_type not null,
  occurred_at      timestamptz not null default now(),
  author_id        uuid not null references members(id),
  -- продажа / услуга
  client_id        uuid references clients(id),
  payment_mode     payment_mode,
  total_amount     numeric(14,2) not null default 0,  -- сумма операции (выручка или закупка)
  paid_amount      numeric(14,2) not null default 0,  -- оплачено сразу
  due_date         date,                              -- срок возврата долга
  -- приход
  supplier_paid    boolean,                           -- оплачено поставщику / в долг (долги поставщикам — после MVP)
  -- списание
  writeoff_reason  writeoff_reason,
  comment          text,
  created_at       timestamptz not null default now(),
  updated_at       timestamptz not null default now(),
  deleted_at       timestamptz,
  deleted_by       uuid references members(id),
  check (paid_amount >= 0 and paid_amount <= total_amount),
  check (payment_mode is null or type in ('sale','service')),
  check (client_id is not null or payment_mode is null or payment_mode = 'paid')
);
create index on operations (business_id, occurred_at desc) where deleted_at is null;
create index on operations (client_id) where deleted_at is null and client_id is not null;

create table operation_lines (
  id            uuid primary key default gen_random_uuid(),
  operation_id  uuid not null references operations(id) on delete cascade,
  business_id   uuid not null references businesses(id) on delete cascade,
  item_id       uuid not null references items(id),
  qty           numeric(16,3) not null,     -- в базовых единицах; для инвентаризации — фактический остаток
  price_type    price_type,                 -- для продажи
  unit_price    numeric(14,2),              -- за 1 продажную (или закупочную для прихода) единицу, как ввели
  amount        numeric(14,2) not null default 0
);
create index on operation_lines (operation_id);

-- Себестоимость — только в движениях (хозяин видит, работник нет)
create table stock_moves (
  id            bigint generated always as identity primary key,
  business_id   uuid not null references businesses(id) on delete cascade,
  operation_id  uuid not null references operations(id) on delete cascade,
  item_id       uuid not null references items(id),
  qty           numeric(16,3) not null,     -- +приход / −расход, в базовых единицах
  cost          numeric(14,4) not null,     -- стоимость движения по средней цене (тот же знак)
  occurred_at   timestamptz not null,
  is_void       boolean not null default false  -- true, если операция удалена или переписана
);
create index on stock_moves (item_id, occurred_at) where not is_void;
create index on stock_moves (business_id, occurred_at) where not is_void;

-- ---------------------------------------------------------------------
-- Долги: погашения
-- ---------------------------------------------------------------------
create table repayments (
  id          uuid primary key default gen_random_uuid(),
  business_id uuid not null references businesses(id) on delete cascade,
  client_id   uuid not null references clients(id),
  amount      numeric(14,2) not null check (amount > 0),
  paid_at     timestamptz not null default now(),
  author_id   uuid not null references members(id),
  deleted_at  timestamptz,
  created_at  timestamptz not null default now()
);
create index on repayments (client_id) where deleted_at is null;

-- ---------------------------------------------------------------------
-- Расходы (зарплаты — из members.salary_*)
-- ---------------------------------------------------------------------
create table expenses (
  id          uuid primary key default gen_random_uuid(),
  business_id uuid not null references businesses(id) on delete cascade,
  title       text not null,                 -- «Аренда цеха», «Свет и газ», «Транспорт»
  category    text not null default 'other', -- rent | utilities | transport | supplies | other
  amount      numeric(14,2) not null check (amount >= 0),
  period      expense_period not null,
  starts_on   date not null,                 -- для once — дата расхода
  ends_on     date,                          -- для monthly — до какого дня действует (null = бессрочно)
  created_by  uuid references members(id),
  created_at  timestamptz not null default now(),
  deleted_at  timestamptz
);
create index on expenses (business_id) where deleted_at is null;

-- ---------------------------------------------------------------------
-- Журнал изменений
-- ---------------------------------------------------------------------
create table change_log (
  id          bigint generated always as identity primary key,
  business_id uuid not null references businesses(id) on delete cascade,
  entity      text not null,           -- 'operation' | 'repayment' | 'item' | 'expense' | 'member'
  entity_id   uuid not null,
  action      text not null check (action in ('update', 'delete')),
  actor_id    uuid not null references members(id),
  before      jsonb,
  after       jsonb,
  at          timestamptz not null default now()
);
create index on change_log (business_id, at desc);

-- =====================================================================
-- Помощники для RLS
-- =====================================================================
create or replace function my_member_id(bid uuid) returns uuid
language sql stable security definer set search_path = public as $$
  select id from members
  where business_id = bid and user_id = auth.uid() and is_active
$$;

create or replace function is_member(bid uuid) returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from members
                 where business_id = bid and user_id = auth.uid() and is_active)
$$;

create or replace function is_owner(bid uuid) returns boolean
language sql stable security definer set search_path = public as $$
  select exists (select 1 from members
                 where business_id = bid and user_id = auth.uid() and is_active and role = 'owner')
$$;

create or replace function biz_today(bid uuid) returns date
language sql stable security definer set search_path = public as $$
  select (now() at time zone b.timezone)::date from businesses b where b.id = bid
$$;

create or replace function biz_day(bid uuid, ts timestamptz) returns date
language sql stable security definer set search_path = public as $$
  select (ts at time zone b.timezone)::date from businesses b where b.id = bid
$$;

-- =====================================================================
-- RLS
-- =====================================================================
alter table profiles        enable row level security;
alter table businesses      enable row level security;
alter table members         enable row level security;
alter table items           enable row level security;
alter table item_costs      enable row level security;
alter table recipe_lines    enable row level security;
alter table clients         enable row level security;
alter table operations      enable row level security;
alter table operation_lines enable row level security;
alter table stock_moves     enable row level security;
alter table repayments      enable row level security;
alter table expenses        enable row level security;
alter table change_log      enable row level security;

create policy own_profile on profiles for all
  using (user_id = auth.uid()) with check (user_id = auth.uid());

create policy biz_read  on businesses for select using (is_member(id));
create policy biz_write on businesses for update using (is_owner(id)) with check (is_owner(id));

-- Участники: хозяин видит всех и управляет; работник видит только себя
create policy members_read on members for select
  using (is_owner(business_id) or user_id = auth.uid());
create policy members_owner_write on members for all
  using (is_owner(business_id)) with check (is_owner(business_id));
-- PIN и счётчики попыток не читает и не пишет никто, кроме функций.
-- Права по колонкам: клиент должен выбирать колонки явно (select("*") на members вернёт permission denied).
revoke select, insert, update on members from anon, authenticated;
grant select (id, business_id, user_id, role, display_name, job_title, salary_amount, salary_period,
              is_active, joined_at, last_seen_at, login_code, invite_expires_at, created_at)
  on members to authenticated;
grant update (display_name, job_title, salary_amount, salary_period, is_active) on members to authenticated;


-- Позиции и рецепты: читают все участники, меняет хозяин
create policy items_read  on items for select using (is_member(business_id));
create policy items_write on items for all using (is_owner(business_id)) with check (is_owner(business_id));
create policy recipes_read  on recipe_lines for select using (is_member(business_id));
create policy recipes_write on recipe_lines for all using (is_owner(business_id)) with check (is_owner(business_id));
create policy item_costs_owner on item_costs for all using (is_owner(business_id)) with check (is_owner(business_id));

-- Клиенты: все участники (работник продаёт в долг и создаёт клиента)
create policy clients_read   on clients for select using (is_member(business_id));
create policy clients_insert on clients for insert with check (is_member(business_id));
create policy clients_update on clients for update using (is_owner(business_id)) with check (is_owner(business_id));

-- Операции: хозяин видит все, работник — только свои. Запись — только через RPC.
create policy ops_read on operations for select
  using (is_owner(business_id) or author_id = my_member_id(business_id));
create policy lines_read on operation_lines for select
  using (exists (select 1 from operations o where o.id = operation_id
                 and (is_owner(o.business_id) or o.author_id = my_member_id(o.business_id))));

-- Себестоимость, погашения, расходы, журнал — только хозяин
create policy moves_owner      on stock_moves for select using (is_owner(business_id));
create policy repayments_owner on repayments  for select using (is_owner(business_id));
create policy expenses_owner   on expenses    for all using (is_owner(business_id)) with check (is_owner(business_id));
create policy log_owner        on change_log  for select using (is_owner(business_id));

-- Запись в операции, строки, движения, погашения, журнал — только через функции ниже
revoke insert, update, delete on operations, operation_lines, stock_moves, repayments, change_log from anon, authenticated;

-- =====================================================================
-- Склад: остатки и средняя себестоимость
-- =====================================================================
create or replace function item_stock(p_item uuid, p_before timestamptz default 'infinity')
returns numeric language sql stable security definer set search_path = public as $$
  select coalesce(sum(qty), 0) from stock_moves
  where item_id = p_item and not is_void and occurred_at <= p_before
$$;

-- Средняя себестоимость 1 базовой единицы (по остатку); если остатка нет — по последней закупке
create or replace function item_avg_cost(p_item uuid, p_before timestamptz default 'infinity')
returns numeric language plpgsql stable security definer set search_path = public as $$
declare q numeric; c numeric; last_price numeric; pu numeric;
begin
  select coalesce(sum(qty),0), coalesce(sum(cost),0) into q, c
  from stock_moves where item_id = p_item and not is_void and occurred_at <= p_before;
  if q > 0 and c > 0 then return c / q; end if;
  select ic.last_purchase_price, i.purchase_unit_size into last_price, pu
  from items i left join item_costs ic on ic.item_id = i.id where i.id = p_item;
  if last_price is not null and pu is not null then return last_price / pu; end if;
  return 0;
end $$;

-- Остатки для экрана «Склад» (без цен — доступно работнику)
create or replace function get_stock(p_business uuid)
returns table (item_id uuid, name text, kind item_kind, category text, base_unit base_unit,
               purchase_unit_name text, purchase_unit_size numeric,
               sale_unit_name text, sale_unit_size numeric,
               qty numeric, min_stock numeric, is_low boolean,
               avg_daily_use numeric, days_left numeric)
language sql stable security definer set search_path = public as $$
  with s as (
    select m.item_id, sum(m.qty) qty,
           -- средний расход за 7 дней: только списание сырья/товара (отрицательные движения, кроме инвентаризации)
           -sum(case when m.qty < 0 and m.occurred_at > now() - interval '7 days'
                      and o.type <> 'inventory' then m.qty else 0 end) / 7.0 as use7
    from stock_moves m join operations o on o.id = m.operation_id
    where m.business_id = p_business and not m.is_void
    group by m.item_id
  )
  select i.id, i.name, i.kind, i.category, i.base_unit,
         i.purchase_unit_name, i.purchase_unit_size, i.sale_unit_name, i.sale_unit_size,
         coalesce(s.qty,0), i.min_stock,
         i.min_stock is not null and coalesce(s.qty,0) < i.min_stock,
         nullif(s.use7, 0),
         case when coalesce(s.use7,0) > 0 then floor(coalesce(s.qty,0) / s.use7) end
  from items i left join s on s.item_id = i.id
  where i.business_id = p_business and i.kind <> 'service' and not i.is_archived
    and is_member(p_business)
  order by (i.min_stock is not null and coalesce(s.qty,0) < i.min_stock) desc, i.name
$$;

-- =====================================================================
-- Создание бизнеса (онбординг, шаг O3–O4)
-- =====================================================================
create or replace function create_business(p_name text, p_type business_type, p_city text default null,
                                           p_owner_name text default null)
returns uuid language plpgsql security definer set search_path = public as $$
declare bid uuid;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;
  insert into businesses(name, type, city, created_by) values (p_name, p_type, p_city, auth.uid())
  returning id into bid;
  insert into members(business_id, user_id, role, display_name, joined_at)
  values (bid, auth.uid(), 'owner', coalesce(p_owner_name, 'Хозяин'), now());
  return bid;
end $$;

-- =====================================================================
-- Работник: приглашение (O8 / N2) и вход по коду + PIN (W0)
-- Решение автора: работник входит САМ, на любом телефоне — по своему коду и PIN.
--   • Хозяин создаёт работника → получает 6-значный код (для первого входа действует 24 часа).
--   • Первый вход: код → работник придумывает PIN (4 цифры, хранится bcrypt-хэшем).
--   • Дальше код становится постоянным: на новом телефоне работник вводит код + PIN сам.
--   • 5 неверных PIN подряд → блок на 15 минут. Хозяин может выдать новый код и сбросить PIN (N2).
-- =====================================================================
create or replace function _new_login_code() returns char(6)
language plpgsql volatile security definer set search_path = public as $$
declare c text; tries int := 0;
begin
  loop
    c := lpad((floor(random()*1000000))::int::text, 6, '0');
    exit when not exists (select 1 from members where login_code = c);
    tries := tries + 1; if tries > 50 then raise exception 'code_generation_failed'; end if;
  end loop;
  return c;
end $$;

create or replace function create_invite(p_business uuid, p_display_name text, p_job_title text default null,
                                         p_salary numeric default null, p_period pay_period default null,
                                         p_member uuid default null)  -- p_member: новый код + сброс PIN существующему
returns table (member_id uuid, code text, expires_at timestamptz)
language plpgsql security definer set search_path = public as $$
declare mid uuid; c char(6) := _new_login_code();
begin
  if not is_owner(p_business) then raise exception 'forbidden'; end if;
  if p_member is null then
    insert into members(business_id, role, display_name, job_title, salary_amount, salary_period,
                        login_code, invite_expires_at)
    values (p_business, 'worker', p_display_name, p_job_title, p_salary, p_period,
            c, now() + interval '24 hours') returning id into mid;
  else
    update members set login_code = c, invite_expires_at = now() + interval '24 hours',
                       pin_hash = null, pin_failed = 0, pin_locked_until = null, user_id = null
    where id = p_member and business_id = p_business and role = 'worker' returning id into mid;
    if mid is null then raise exception 'member_not_found'; end if;
  end if;
  return query select mid, c::text, now() + interval '24 hours';
end $$;

-- Предпросмотр на W0: «Вас приглашает Пекарня «Нон» · Карим ака»; first_login = нужно придумать PIN
create or replace function peek_invite(p_code text)
returns table (business_name text, owner_name text, worker_name text, first_login boolean)
language sql stable security definer set search_path = public as $$
  select b.name, o.display_name, w.display_name, w.pin_hash is null
  from members w join businesses b on b.id = w.business_id
  left join members o on o.business_id = b.id and o.role = 'owner'
  where w.login_code = p_code and w.role = 'worker' and w.is_active
    and (w.pin_hash is not null or w.invite_expires_at > now())
  limit 1
$$;

-- Вход работника. Перед вызовом приложение делает supabase.auth.signInAnonymously().
-- Первый вход — задаёт PIN; следующие — проверяет. Текущий телефон становится телефоном работника.
create or replace function worker_login(p_code text, p_pin text)
returns table (business_id uuid, error text) language plpgsql security definer set search_path = public as $$
declare w members;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;
  if p_pin !~ '^[0-9]{4}$' then raise exception 'pin_format'; end if;
  select * into w from members where login_code = p_code and role = 'worker' and is_active for update;
  if w.id is null then raise exception 'invite_invalid_or_expired'; end if;
  if w.pin_locked_until is not null and w.pin_locked_until > now() then
    raise exception 'pin_locked' using detail = w.pin_locked_until::text;
  end if;
  if w.pin_hash is null then
    if w.invite_expires_at is null or w.invite_expires_at < now() then raise exception 'invite_invalid_or_expired'; end if;
    update members set pin_hash = extensions.crypt(p_pin, extensions.gen_salt('bf')), pin_failed = 0, invite_expires_at = null
    where id = w.id;
  elsif w.pin_hash <> extensions.crypt(p_pin, w.pin_hash) then
    update members set pin_failed = pin_failed + 1,
           pin_locked_until = case when pin_failed + 1 >= 5 then now() + interval '15 minutes' end
    where id = w.id;
    -- не raise: иначе откатится счётчик попыток
    return query select null::uuid, 'pin_wrong'::text; return;
  end if;
  update members set user_id = auth.uid(), pin_failed = 0, pin_locked_until = null,
                     joined_at = coalesce(joined_at, now()), last_seen_at = now()
  where id = w.id;
  insert into profiles(user_id, full_name) values (auth.uid(), w.display_name)
  on conflict (user_id) do nothing;
  return query select w.business_id, null::text;
end $$;

-- =====================================================================
-- Операции
-- =====================================================================
-- Внутреннее: записать движения склада для операции (вызывается из create/update)
create or replace function _apply_moves(p_op uuid)
returns void language plpgsql security definer set search_path = public as $$
declare op operations; ln record; rl record; avgc numeric; book numeric; diff numeric;
        it items; consumed_cost numeric; total_cost numeric; n numeric;
begin
  select * into op from operations where id = p_op;
  for ln in select * from operation_lines where operation_id = p_op loop
    select * into it from items where id = ln.item_id;
    if op.type = 'receipt' then
      -- цена за закупочную единицу → стоимость партии
      insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
      values (op.business_id, op.id, ln.item_id, ln.qty,
              coalesce(ln.amount, 0), op.occurred_at);

    elsif op.type in ('sale', 'service', 'writeoff') then
      if it.kind = 'service' then
        -- Услуга. Правило: экран P5 заранее подставляет материалы из рецепта отдельными строками
        -- (мастер может заменить марку масла или добавить фильтр) — тогда списываются только они.
        -- Если материалов в операции нет совсем, списываем по рецепту.
        if not exists (select 1 from operation_lines x join items xi on xi.id = x.item_id
                       where x.operation_id = p_op and xi.kind <> 'service') then
          n := ln.qty / it.recipe_yield;
          for rl in select * from recipe_lines where item_id = it.id loop
            avgc := item_avg_cost(rl.component_id, op.occurred_at);
            insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
            values (op.business_id, op.id, rl.component_id, -rl.qty*n, -rl.qty*n*avgc, op.occurred_at);
          end loop;
        end if;
      else
        avgc := item_avg_cost(ln.item_id, op.occurred_at);
        insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
        values (op.business_id, op.id, ln.item_id, -ln.qty, -ln.qty*avgc, op.occurred_at);
      end if;

    elsif op.type = 'production' then
      n := ln.qty / it.recipe_yield;
      total_cost := 0;
      for rl in select * from recipe_lines where item_id = ln.item_id loop
        avgc := item_avg_cost(rl.component_id, op.occurred_at);
        consumed_cost := rl.qty * n * avgc;
        total_cost := total_cost + consumed_cost;
        insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
        values (op.business_id, op.id, rl.component_id, -rl.qty*n, -consumed_cost, op.occurred_at);
      end loop;
      insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
      values (op.business_id, op.id, ln.item_id, ln.qty, total_cost, op.occurred_at);

    elsif op.type = 'inventory' then
      -- ln.qty = фактический остаток; движение = факт − учёт
      book := item_stock(ln.item_id, op.occurred_at);
      diff := ln.qty - book;
      if diff <> 0 then
        avgc := item_avg_cost(ln.item_id, op.occurred_at);
        insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
        values (op.business_id, op.id, ln.item_id, diff, diff*avgc, op.occurred_at);
      end if;
    end if;
  end loop;
end $$;

-- Создать операцию.
-- p jsonb:
-- {
--   "business_id": uuid, "type": "sale"|"receipt"|"production"|"service"|"writeoff"|"inventory",
--   "occurred_at": timestamptz?,                 -- по умолчанию now()
--   "client_id": uuid?, "payment_mode": "paid"|"credit"|"partial"?, "paid_amount": number?, "due_date": date?,
--   "supplier_paid": bool?, "writeoff_reason": "defect"|...?, "comment": text?,
--   "allow_negative": bool?,                     -- продать больше, чем на складе (после экрана P3)
--   "lines": [ { "item_id": uuid, "qty": number (в базовых ед.), "price_type": "retail"|"wholesale"?,
--                "unit_price": number?, "amount": number? } ]
-- }
-- Цена: если amount не передан, для продажи считается qty / sale_unit_size * цена по price_type.
create or replace function create_operation(p jsonb)
returns uuid language plpgsql security definer set search_path = public as $$
declare bid uuid := (p->>'business_id')::uuid;
        me uuid; opid uuid; t op_type := (p->>'type')::op_type;
        ln jsonb; it items; amt numeric; total numeric := 0; paid numeric; pm payment_mode;
        stock numeric; uprice numeric;
begin
  me := my_member_id(bid);
  if me is null then raise exception 'forbidden'; end if;
  if t = 'inventory' and not is_owner(bid) then raise exception 'forbidden_owner_only'; end if;
  if jsonb_array_length(coalesce(p->'lines','[]')) = 0 then raise exception 'no_lines'; end if;

  pm := nullif(p->>'payment_mode','')::payment_mode;
  if t in ('sale','service') and pm is null then pm := 'paid'; end if;
  if pm in ('credit','partial') and (p->>'client_id') is null then raise exception 'client_required_for_credit'; end if;

  insert into operations(business_id, type, occurred_at, author_id, client_id, payment_mode, due_date,
                         supplier_paid, writeoff_reason, comment)
  values (bid, t, coalesce((p->>'occurred_at')::timestamptz, now()), me,
          (p->>'client_id')::uuid, pm, (p->>'due_date')::date,
          (p->>'supplier_paid')::boolean, (p->>'writeoff_reason')::writeoff_reason, p->>'comment')
  returning id into opid;

  for ln in select * from jsonb_array_elements(p->'lines') loop
    select * into it from items where id = (ln->>'item_id')::uuid and business_id = bid;
    if it.id is null then raise exception 'item_not_found'; end if;
    if (ln->>'qty')::numeric <= 0 and t <> 'inventory' then raise exception 'qty_must_be_positive'; end if;

    -- проверка остатка (экран P3 «Не хватает»)
    if t in ('sale','writeoff') and it.kind <> 'service'
       and not coalesce((p->>'allow_negative')::boolean, false) then
      stock := item_stock(it.id);
      if stock < (ln->>'qty')::numeric then
        raise exception 'not_enough_stock' using detail = json_build_object('item_id', it.id, 'stock', stock)::text;
      end if;
    end if;

    uprice := (ln->>'unit_price')::numeric;
    amt := (ln->>'amount')::numeric;
    if amt is null and t in ('sale','service') then
      uprice := coalesce(uprice, case when ln->>'price_type' = 'wholesale' then it.wholesale_price else it.retail_price end, 0);
      amt := round((ln->>'qty')::numeric / it.sale_unit_size * uprice, 2);
    elsif amt is null and t = 'receipt' and uprice is not null and it.purchase_unit_size is not null then
      amt := round((ln->>'qty')::numeric / it.purchase_unit_size * uprice, 2);
    end if;
    amt := coalesce(amt, 0);

    insert into operation_lines(operation_id, business_id, item_id, qty, price_type, unit_price, amount)
    values (opid, bid, it.id, (ln->>'qty')::numeric,
            coalesce(nullif(ln->>'price_type','')::price_type, case when t in ('sale','service') then 'retail'::price_type end),
            uprice, amt);
    total := total + amt;

    if t = 'receipt' and uprice is not null and is_owner(bid) then
      insert into item_costs(item_id, business_id, last_purchase_price) values (it.id, bid, uprice)
      on conflict (item_id) do update set last_purchase_price = excluded.last_purchase_price, updated_at = now();
    end if;
  end loop;

  paid := case pm when 'paid' then total when 'credit' then 0
                  when 'partial' then least(coalesce((p->>'paid_amount')::numeric, 0), total)
                  else total end;
  update operations set total_amount = total, paid_amount = paid where id = opid;

  perform _apply_moves(opid);
  update members set last_seen_at = now() where id = me;
  return opid;
end $$;

-- Исправить операцию: хозяин — любую; работник — свою и только в тот же день.
-- Технически: старые движения гасятся (is_void), строки переписываются, движения пересчитываются.
create or replace function update_operation(p_op uuid, p jsonb)
returns uuid language plpgsql security definer set search_path = public as $$
declare op operations; me uuid; before jsonb; newid uuid;
begin
  select * into op from operations where id = p_op and deleted_at is null for update;
  if op.id is null then raise exception 'not_found'; end if;
  me := my_member_id(op.business_id);
  if me is null then raise exception 'forbidden'; end if;
  if not is_owner(op.business_id) and
     (op.author_id <> me or biz_day(op.business_id, op.created_at) <> biz_today(op.business_id)) then
    raise exception 'edit_window_closed';
  end if;
  select to_jsonb(op) || jsonb_build_object('lines', (select jsonb_agg(to_jsonb(l)) from operation_lines l where l.operation_id = op.id))
    into before;

  -- создаём новую версию с тем же временем, старую помечаем удалённой
  update stock_moves set is_void = true where operation_id = op.id;
  update operations set deleted_at = now(), deleted_by = me where id = op.id;
  newid := create_operation(p || jsonb_build_object('business_id', op.business_id, 'type', op.type,
                                                    'occurred_at', coalesce(p->>'occurred_at', op.occurred_at::text),
                                                    'allow_negative', true));
  update operations set author_id = op.author_id where id = newid; -- автор остаётся прежним

  insert into change_log(business_id, entity, entity_id, action, actor_id, before, after)
  values (op.business_id, 'operation', op.id, 'update', me, before,
          (select to_jsonb(o) || jsonb_build_object('id_new', newid, 'lines',
             (select jsonb_agg(to_jsonb(l)) from operation_lines l where l.operation_id = newid))
           from operations o where o.id = newid));
  return newid;
end $$;

-- Удалить операцию (N4): только хозяин; товар возвращается на склад, запись — в журнал
create or replace function delete_operation(p_op uuid)
returns void language plpgsql security definer set search_path = public as $$
declare op operations; me uuid;
begin
  select * into op from operations where id = p_op and deleted_at is null for update;
  if op.id is null then raise exception 'not_found'; end if;
  if not is_owner(op.business_id) then raise exception 'forbidden_owner_only'; end if;
  me := my_member_id(op.business_id);
  update stock_moves set is_void = true where operation_id = op.id;
  update operations set deleted_at = now(), deleted_by = me where id = op.id;
  insert into change_log(business_id, entity, entity_id, action, actor_id, before)
  values (op.business_id, 'operation', op.id, 'delete', me,
          to_jsonb(op) || jsonb_build_object('lines', (select jsonb_agg(to_jsonb(l)) from operation_lines l where l.operation_id = op.id)));
end $$;

-- =====================================================================
-- Долги
-- =====================================================================
-- Погашение (D3). Вносит хозяин (работник — после MVP, если попросят пилоты).
create or replace function add_repayment(p_client uuid, p_amount numeric, p_paid_at timestamptz default now())
returns uuid language plpgsql security definer set search_path = public as $$
declare bid uuid; rid uuid;
begin
  select business_id into bid from clients where id = p_client;
  if not is_owner(bid) then raise exception 'forbidden_owner_only'; end if;
  insert into repayments(business_id, client_id, amount, paid_at, author_id)
  values (bid, p_client, p_amount, p_paid_at, my_member_id(bid)) returning id into rid;
  return rid;
end $$;

-- Новый срок (D2): переносит срок всех непогашенных долгов клиента
create or replace function set_client_due(p_client uuid, p_due date)
returns void language plpgsql security definer set search_path = public as $$
declare bid uuid;
begin
  select business_id into bid from clients where id = p_client;
  if not is_owner(bid) then raise exception 'forbidden_owner_only'; end if;
  update operations o set due_date = p_due
  from client_debt_ops(p_client) d where d.operation_id = o.id and d.open_amount > 0;
end $$;

-- Долговые операции клиента с распределением погашений по FIFO (самые старые гасятся первыми)
create or replace function client_debt_ops(p_client uuid)
returns table (operation_id uuid, occurred_at timestamptz, author_id uuid, debt numeric,
               due_date date, open_amount numeric)
language sql stable security definer set search_path = public as $$
  with d as (
    select o.id, o.occurred_at, o.author_id, (o.total_amount - o.paid_amount) as debt, o.due_date,
           sum(o.total_amount - o.paid_amount) over (order by o.occurred_at, o.id) as cum
    from operations o
    where o.client_id = p_client and o.deleted_at is null and o.total_amount > o.paid_amount
  ), r as (
    select coalesce(sum(amount), 0) as repaid from repayments where client_id = p_client and deleted_at is null
  )
  select d.id, d.occurred_at, d.author_id, d.debt, d.due_date,
         greatest(0, least(d.debt, d.cum - r.repaid)) as open_amount
  from d, r
  order by d.occurred_at
$$;

-- Карточка должника (D2): долги клиента с остатком по каждой операции — только хозяин
create or replace function get_client_debts(p_client uuid)
returns table (operation_id uuid, occurred_at timestamptz, author_id uuid, debt numeric,
               due_date date, open_amount numeric)
language sql stable security definer set search_path = public as $$
  select d.* from client_debt_ops(p_client) d
  where is_owner((select business_id from clients where id = p_client))
$$;

-- Список должников (D1): остаток, ближайший срок, просрочка
create or replace function get_debtors(p_business uuid)
returns table (client_id uuid, name text, phone text, balance numeric,
               oldest_open_at timestamptz, due_date date, overdue_days int)
language sql stable security definer set search_path = public as $$
  select c.id, c.name, c.phone, x.balance, x.oldest, x.due,
         case when x.due < biz_today(p_business) then biz_today(p_business) - x.due end
  from clients c
  cross join lateral (
    select sum(open_amount) as balance,
           min(occurred_at) filter (where open_amount > 0) as oldest,
           min(due_date)    filter (where open_amount > 0) as due
    from client_debt_ops(c.id)
  ) x
  where c.business_id = p_business and is_owner(p_business) and x.balance > 0
  order by (x.due < biz_today(p_business)) desc nulls last, x.due nulls last, x.balance desc
$$;

-- =====================================================================
-- Прибыль и отчёты (только хозяин)
-- =====================================================================
-- Расходы за день: разовые — целиком в свой день; месячные и месячные зарплаты — сумма / число дней в месяце;
-- дневные зарплаты — каждый календарный день, пока работник активен (с joined_at).
create or replace function day_expenses(p_business uuid, p_day date)
returns table (kind text, title text, amount numeric)
language sql stable security definer set search_path = public as $$
  with dim as (select extract(day from (date_trunc('month', p_day) + interval '1 month - 1 day'))::numeric as n)
  select 'salary', m.display_name,
         round(case m.salary_period when 'daily' then m.salary_amount else m.salary_amount / dim.n end, 2)
  from members m, dim
  where m.business_id = p_business and is_owner(p_business) and m.salary_amount is not null and m.is_active
    and m.joined_at is not null and biz_day(p_business, m.joined_at) <= p_day
  union all
  select 'expense', e.title,
         round(case e.period when 'once' then e.amount else e.amount / dim.n end, 2)
  from expenses e, dim
  where e.business_id = p_business and is_owner(p_business) and e.deleted_at is null
    and ((e.period = 'once' and e.starts_on = p_day)
      or (e.period = 'monthly' and e.starts_on <= p_day and (e.ends_on is null or e.ends_on >= p_day)))
$$;

-- Итог дня (H1/H2): выручка, себестоимость проданного, расходы, чистая прибыль
create or replace function day_summary(p_business uuid, p_day date)
returns table (revenue numeric, cogs numeric, writeoff_loss numeric, salaries numeric, other_expenses numeric,
               net_profit numeric, sales_count int, debts_given numeric)
language plpgsql stable security definer set search_path = public as $$
declare r numeric; c numeric; w numeric; s numeric; e numeric; n int; dg numeric;
begin
  if not is_owner(p_business) then raise exception 'forbidden_owner_only'; end if;
  select coalesce(sum(o.total_amount),0), count(*), coalesce(sum(o.total_amount - o.paid_amount),0)
    into r, n, dg
  from operations o where o.business_id = p_business and o.deleted_at is null
    and o.type in ('sale','service') and biz_day(p_business, o.occurred_at) = p_day;
  select coalesce(-sum(m.cost) filter (where o.type in ('sale','service')),0),
         coalesce(-sum(m.cost) filter (where o.type in ('writeoff','inventory')),0)
    into c, w
  from stock_moves m join operations o on o.id = m.operation_id
  where m.business_id = p_business and not m.is_void and biz_day(p_business, m.occurred_at) = p_day;
  select coalesce(sum(amount) filter (where kind='salary'),0), coalesce(sum(amount) filter (where kind='expense'),0)
    into s, e from day_expenses(p_business, p_day);
  return query select r, round(c,2), round(w,2), s, e, round(r - c - w - s - e, 2), n, dg;
end $$;

-- Отчёт за период (R1): по дням
create or replace function period_report(p_business uuid, p_from date, p_to date)
returns table (day date, revenue numeric, cogs numeric, expenses numeric, net_profit numeric)
language sql stable security definer set search_path = public as $$
  select d::date, s.revenue, s.cogs + s.writeoff_loss, s.salaries + s.other_expenses, s.net_profit
  from generate_series(p_from, p_to, interval '1 day') d
  cross join lateral day_summary(p_business, d::date) s
$$;

-- Что продаётся лучше (R1)
create or replace function top_items(p_business uuid, p_from date, p_to date, p_limit int default 5)
returns table (item_id uuid, name text, qty numeric, revenue numeric)
language sql stable security definer set search_path = public as $$
  select i.id, i.name, sum(l.qty), sum(l.amount)
  from operation_lines l join operations o on o.id = l.operation_id join items i on i.id = l.item_id
  where o.business_id = p_business and o.deleted_at is null and o.type in ('sale','service')
    and biz_day(p_business, o.occurred_at) between p_from and p_to and is_owner(p_business)
  group by i.id, i.name order by sum(l.amount) desc limit p_limit
$$;

-- Кто сколько внёс (R1)
create or replace function sales_by_member(p_business uuid, p_from date, p_to date)
returns table (member_id uuid, name text, revenue numeric, share numeric)
language sql stable security definer set search_path = public as $$
  with s as (
    select o.author_id, sum(o.total_amount) rev from operations o
    where o.business_id = p_business and o.deleted_at is null and o.type in ('sale','service')
      and biz_day(p_business, o.occurred_at) between p_from and p_to and is_owner(p_business)
    group by o.author_id)
  select m.id, m.display_name, s.rev, round(100 * s.rev / nullif(sum(s.rev) over (), 0), 0)
  from s join members m on m.id = s.author_id order by s.rev desc
$$;

-- Итог дня для работника (W1): только свои продажи, без себестоимости
create or replace function my_day(p_business uuid)
returns table (sales_count int, revenue numeric)
language sql stable security definer set search_path = public as $$
  select count(*)::int, coalesce(sum(total_amount),0) from operations
  where business_id = p_business and author_id = my_member_id(p_business) and deleted_at is null
    and type in ('sale','service') and biz_day(p_business, occurred_at) = biz_today(p_business)
$$;

-- Права на вызов функций.
-- Внутренние функции (себестоимость, остатки по одной позиции, расходы дня, долги по FIFO)
-- наружу не выдаются: их вызывают только функции выше (security definer).
revoke execute on all functions in schema public from public, anon, authenticated;
grant execute on function
  my_member_id(uuid), is_member(uuid), is_owner(uuid), biz_today(uuid), biz_day(uuid, timestamptz),
  create_business(text, business_type, text, text),
  create_invite(uuid, text, text, numeric, pay_period, uuid),
  peek_invite(text), worker_login(text, text),
  create_operation(jsonb), update_operation(uuid, jsonb), delete_operation(uuid),
  add_repayment(uuid, numeric, timestamptz), set_client_due(uuid, date),
  get_stock(uuid), get_debtors(uuid), get_client_debts(uuid),
  day_summary(uuid, date), day_expenses(uuid, date), period_report(uuid, date, date),
  top_items(uuid, date, date, int), sales_by_member(uuid, date, date), my_day(uuid)
to authenticated;
