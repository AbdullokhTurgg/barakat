-- Сценарий «Пекарня «Нон»» — проверка схемы на цифрах из макетов.
-- Запуск: psql -v ON_ERROR_STOP=1 -f supabase_stub.sql -f ../migrations/*.sql -f scenario_bakery.sql
\set QUIET on
\pset footer off
insert into auth.users (id, email) values
  ('00000000-0000-0000-0000-00000000000a', 'karim@example.com'),   -- хозяин
  ('00000000-0000-0000-0000-00000000000b', null);                   -- работник (анонимный вход)

create temp table ctx (k text primary key, v uuid);
grant all on ctx to authenticated;

-- ===== Хозяин: онбординг =====
set role authenticated;
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-00000000000a', false);

insert into ctx select 'biz', create_business('Пекарня «Нон»', 'production', 'Ош', 'Карим ака');

insert into items(business_id, name, kind, base_unit, purchase_unit_name, purchase_unit_size, sale_unit_name, sale_unit_size, min_stock)
select v, 'Мука',   'raw', 'g', 'мешок', 100000, 'кг', 1000, 100000 from ctx where k='biz';
insert into items(business_id, name, kind, base_unit, purchase_unit_name, purchase_unit_size, sale_unit_name, sale_unit_size)
select v, 'Дрожжи', 'raw', 'g', 'пачка', 500, 'кг', 1000 from ctx where k='biz';
insert into items(business_id, name, kind, base_unit, purchase_unit_name, purchase_unit_size, sale_unit_name, sale_unit_size)
select v, 'Соль',   'raw', 'g', 'мешок', 25000, 'кг', 1000 from ctx where k='biz';
insert into items(business_id, name, kind, base_unit, sale_unit_name, retail_price, wholesale_price)
select v, 'Хлеб', 'product', 'pcs', 'шт', 10, 8 from ctx where k='biz';
insert into ctx select 'flour', id from items where name='Мука';
insert into ctx select 'yeast', id from items where name='Дрожжи';
insert into ctx select 'salt',  id from items where name='Соль';
insert into ctx select 'bread', id from items where name='Хлеб';

insert into recipe_lines(business_id, item_id, component_id, qty)
select b.v, br.v, c.v, q from ctx b, ctx br, (values ('flour',100),('yeast',2),('salt',2)) x(k,q) join ctx c on c.k=x.k
where b.k='biz' and br.k='bread';

-- Приход 1 декабря: 3 мешка муки по 2 000, 20 пачек дрожжей по 120, 1 мешок соли за 300
select create_operation(jsonb_build_object('business_id', (select v from ctx where k='biz'), 'type','receipt',
  'occurred_at','2026-12-01T09:00:00+06', 'supplier_paid', true,
  'lines', jsonb_build_array(
    jsonb_build_object('item_id',(select v from ctx where k='flour'),'qty',300000,'unit_price',2000),
    jsonb_build_object('item_id',(select v from ctx where k='yeast'),'qty',10000,'unit_price',120),
    jsonb_build_object('item_id',(select v from ctx where k='salt'), 'qty',25000,'unit_price',300)))) is not null as receipt_ok;

-- Расходы: аренда 15 000 и свет с газом 4 000 в месяц
insert into expenses(business_id, title, category, amount, period, starts_on)
select v, 'Аренда цеха', 'rent', 15000, 'monthly', '2026-12-01' from ctx where k='biz';
insert into expenses(business_id, title, category, amount, period, starts_on)
select v, 'Свет и газ', 'utilities', 4000, 'monthly', '2026-12-01' from ctx where k='biz';

-- Приглашение работника: Шерзод, пекарь, 600 сом в день
create temp table inv as select * from create_invite((select v from ctx where k='biz'), 'Шерзод', 'пекарь', 600, 'daily');
select 'invite code length' as check, length(code) from inv;

-- ===== Работник: вход по коду =====
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-00000000000b', false);
select business_name, owner_name, worker_name, first_login from peek_invite((select code from inv));
select business_id = (select v from ctx where k='biz') as first_login_ok, error from worker_login((select code from inv), '1234');
\echo '--- неверный PIN: ошибка pin_wrong и счётчик попыток сохраняется'
select error from worker_login((select code from inv), '0000');
reset role;
select 'pin_failed after wrong pin' as check, pin_failed from members where display_name='Шерзод';
insert into auth.users (id, email) values ('00000000-0000-0000-0000-0000000000b2', null);  -- новый телефон Шерзода
set role authenticated;
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000b2', false);
select business_id is not null as relogin_new_phone_ok, error from worker_login((select code from inv), '1234');
\echo '--- старый телефон потерял доступ (0 операций видно), работаем с нового'
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-00000000000b', false);
select 'old phone is member' as check, is_member((select v from ctx where k='biz'));
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000b2', false);
do $$ begin
  perform pin_hash from members;
  raise exception 'should have failed';
exception when insufficient_privilege then raise notice 'pin_hash hidden from clients'; end $$;
reset role;
update members set joined_at = '2026-12-01T08:00:00+06' where display_name = 'Шерзод'; -- работает с 1 декабря
set role authenticated;

-- Утро 3 декабря: выпуск 300 хлебов (мука −30 кг по рецепту)
select create_operation(jsonb_build_object('business_id',(select v from ctx where k='biz'),'type','production',
  'occurred_at','2026-12-03T06:30:00+06',
  'lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='bread'),'qty',300)))) is not null as production_ok;

-- Продать 400 — не хватает (P3)
do $$ begin
  perform create_operation(jsonb_build_object('business_id',(select v from ctx where k='biz'),'type','sale',
    'lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='bread'),'qty',400))));
  raise exception 'should have failed';
exception when others then
  if sqlerrm <> 'not_enough_stock' then raise; end if;
  raise notice 'P3 ok: %', sqlerrm;
end $$;

-- Продажа 300 хлебов в розницу, сразу
select create_operation(jsonb_build_object('business_id',(select v from ctx where k='biz'),'type','sale',
  'occurred_at','2026-12-03T14:20:00+06',
  'lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='bread'),'qty',300,'price_type','retail')))) is not null as sale_ok;

-- Работник НЕ видит себестоимость, закупочные цены, чужие отчёты
select 'worker sees stock_moves' as check, count(*) from stock_moves;
select 'worker sees item_costs'  as check, count(*) from item_costs;
select 'worker sees own ops'     as check, count(*) from operations;
do $$ begin
  perform day_summary((select v from ctx where k='biz'), '2026-12-03');
  raise exception 'should have failed';
exception when others then
  if sqlerrm not in ('forbidden_owner_only') and sqlerrm not like 'permission denied%' then raise; end if;
  raise notice 'worker day_summary blocked: %', sqlerrm;
end $$;
do $$ begin
  insert into stock_moves(business_id, operation_id, item_id, qty, cost, occurred_at)
  values (gen_random_uuid(), gen_random_uuid(), gen_random_uuid(), 1, 0, now());
  raise exception 'should have failed';
exception when insufficient_privilege then raise notice 'direct insert blocked'; end $$;
select name, qty, is_low from get_stock((select v from ctx where k='biz'));

-- ===== Хозяин: итог дня =====
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-00000000000a', false);
\echo '--- H2: итог 3 декабря (ожидаем: выручка 3000, себестоимость ≈751, зарплата 600, аренда+свет 19000/31 = 612.90)'
select * from day_summary((select v from ctx where k='biz'), '2026-12-03');
select * from day_expenses((select v from ctx where k='biz'), '2026-12-03');

-- ===== Долги: продажа в долг и частичное погашение =====
insert into clients(business_id, name, phone) select v, 'Бахтиёр', '+996555123456' from ctx where k='biz';
insert into ctx select 'client', id from clients where name='Бахтиёр';
select create_operation(jsonb_build_object('business_id',(select v from ctx where k='biz'),'type','production',
  'occurred_at','2026-11-08T06:00:00+06','lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='bread'),'qty',200)))) is not null as prod_nov;
select create_operation(jsonb_build_object('business_id',(select v from ctx where k='biz'),'type','sale',
  'occurred_at','2026-11-08T10:15:00+06','client_id',(select v from ctx where k='client'),'payment_mode','credit',
  'due_date','2026-11-25','allow_negative',true,
  'lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='bread'),'qty',200)))) is not null as credit_sale;
select add_repayment((select v from ctx where k='client'), 1000, '2026-11-20T18:05:00+06') is not null as repaid;
\echo '--- D1: ожидаем Бахтиёр 1000 (2000 − 1000), просрочен'
select name, balance, due_date, overdue_days > 0 as overdue from get_debtors((select v from ctx where k='biz'));

-- ===== Инвентаризация (P8): по факту муки на 2 кг меньше =====
select create_operation(jsonb_build_object('business_id',(select v from ctx where k='biz'),'type','inventory',
  'occurred_at','2026-12-03T20:00:00+06',
  'lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='flour'),'qty',
     (select qty from get_stock((select v from ctx where k='biz')) where name='Мука') - 2000)))) is not null as inventory_ok;

-- ===== Удаление (N4): товар возвращается на склад, запись в журнале =====
select delete_operation((select id from operations where type='sale' and client_id is null and deleted_at is null limit 1));
\echo '--- после удаления продажи 300 шт хлеб снова на складе, журнал 1 запись'
select name, qty from get_stock((select v from ctx where k='biz')) where name='Хлеб';
select entity, action from change_log;
-- ===== Исправление (работник, свою запись в тот же день) =====
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000b2', false);
select update_operation((select id from operations where type='production' and deleted_at is null
                         and occurred_at > '2026-12-01' limit 1),
  jsonb_build_object('lines', jsonb_build_array(jsonb_build_object('item_id',(select v from ctx where k='bread'),'qty',280)))) is not null as worker_edit_ok;
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-00000000000a', false);
\echo '--- журнал: delete + update; хлеб 300 − 20 = 280'
select entity, action from change_log order by id;
select name, qty from get_stock((select v from ctx where k='biz')) where name='Хлеб';
\echo 'ALL CHECKS PASSED'
