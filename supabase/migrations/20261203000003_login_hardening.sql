-- =====================================================================
-- Barakat — защита входа
--   1. create_business — только для настоящего аккаунта (Google), не для
--      анонимной сессии работника.
--   2. Перебор 6-значных кодов: не больше 10 неверных кодов за 15 минут
--      на одну сессию (peek_invite + worker_login вместе). Потом
--      too_many_attempts до конца окна. Неверный PIN по-прежнему считается
--      отдельно, по работнику (5 → блок на 15 минут).
-- =====================================================================

-- Неудачные попытки ввести код. Пишут только функции ниже; клиенту не видна.
create table code_attempts (
  id      bigint generated always as identity primary key,
  user_id uuid not null,
  at      timestamptz not null default now()
);
create index code_attempts_user_at on code_attempts (user_id, at);
alter table code_attempts enable row level security;
revoke all on code_attempts from anon, authenticated;

-- Внутреннее: бросает too_many_attempts, если лимит исчерпан
create or replace function _check_code_attempts() returns void
language plpgsql security definer set search_path = public as $$
declare n int; first_at timestamptz;
begin
  select count(*), min(at) into n, first_at from code_attempts
  where user_id = auth.uid() and at > now() - interval '15 minutes';
  if n >= 10 then
    raise exception 'too_many_attempts' using detail = (first_at + interval '15 minutes')::text;
  end if;
end $$;

-- Внутреннее: запомнить неверный код (старые записи заодно чистим)
create or replace function _record_code_attempt() returns void
language plpgsql security definer set search_path = public as $$
begin
  delete from code_attempts where at < now() - interval '1 day';
  insert into code_attempts(user_id) values (auth.uid());
end $$;

-- 1. Бизнес создаёт только хозяин с настоящим аккаунтом
create or replace function create_business(p_name text, p_type business_type, p_city text default null,
                                           p_owner_name text default null)
returns uuid language plpgsql security definer set search_path = public as $$
declare bid uuid;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;
  if exists (select 1 from auth.users where id = auth.uid() and is_anonymous) then
    raise exception 'forbidden_anonymous';
  end if;
  insert into businesses(name, type, city, created_by) values (p_name, p_type, p_city, auth.uid())
  returning id into bid;
  insert into members(business_id, user_id, role, display_name, joined_at)
  values (bid, auth.uid(), 'owner', coalesce(p_owner_name, 'Хозяин'), now());
  return bid;
end $$;

-- 2. Предпросмотр приглашения: неверный код считается попыткой.
-- Пустой результат = кода нет или он истёк (без исключения, чтобы попытка сохранилась).
create or replace function peek_invite(p_code text)
returns table (business_name text, owner_name text, worker_name text, first_login boolean)
language plpgsql volatile security definer set search_path = public as $$
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;
  perform _check_code_attempts();
  return query
    select b.name, o.display_name, w.display_name, w.pin_hash is null
    from members w join businesses b on b.id = w.business_id
    left join members o on o.business_id = b.id and o.role = 'owner'
    where w.login_code = p_code and w.role = 'worker' and w.is_active
      and (w.pin_hash is not null or w.invite_expires_at > now())
    limit 1;
  if not found then perform _record_code_attempt(); end if;
end $$;

-- Вход работника. Неверный или истёкший код теперь возвращается в поле error
-- ('invite_invalid_or_expired'), а не исключением — чтобы попытка сохранилась.
create or replace function worker_login(p_code text, p_pin text)
returns table (business_id uuid, error text) language plpgsql security definer set search_path = public as $$
declare w members;
begin
  if auth.uid() is null then raise exception 'not_authenticated'; end if;
  if p_pin !~ '^[0-9]{4}$' then raise exception 'pin_format'; end if;
  perform _check_code_attempts();
  select * into w from members where login_code = p_code and role = 'worker' and is_active for update;
  if w.id is null or (w.pin_hash is null and (w.invite_expires_at is null or w.invite_expires_at < now())) then
    perform _record_code_attempt();
    return query select null::uuid, 'invite_invalid_or_expired'::text; return;
  end if;
  if w.pin_locked_until is not null and w.pin_locked_until > now() then
    raise exception 'pin_locked' using detail = w.pin_locked_until::text;
  end if;
  if w.pin_hash is null then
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

-- Внутренние функции наружу не выдаём
revoke execute on function _check_code_attempts(), _record_code_attempt() from public, anon, authenticated;
