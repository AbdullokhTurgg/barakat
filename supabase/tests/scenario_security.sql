-- Сценарий «Защита входа» (миграция 0003).
-- Ожидаем: анонимная сессия не создаёт бизнес; 10 неверных кодов → too_many_attempts;
-- неверный код в worker_login приходит в поле error; верный код после блокировки другой сессии работает.
\set QUIET on
\pset footer off
reset role;
insert into auth.users (id, email, is_anonymous) values
  ('00000000-0000-0000-0000-0000000000d1', 'owner2@example.com', false),  -- хозяин (Google)
  ('00000000-0000-0000-0000-0000000000d2', null, true),                   -- анонимная сессия, перебирает коды
  ('00000000-0000-0000-0000-0000000000d3', null, true);                   -- анонимная сессия, настоящий работник
set role authenticated;

-- 1. Анонимная сессия не может создать бизнес
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000d2', false);
do $$ begin
  perform create_business('Чужой бизнес', 'trade', 'Ош', 'Аноним');
  raise exception 'anonymous create_business should have failed';
exception when others then
  if sqlerrm <> 'forbidden_anonymous' then raise; end if;
end $$;

-- Хозяин с настоящим аккаунтом создаёт бизнес и приглашает работника
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000d1', false);
create temp table sec_ctx (k text primary key, v text);
grant all on sec_ctx to authenticated;
insert into sec_ctx select 'biz', create_business('Точка «Сават»', 'trade', 'Ош', 'Хозяин')::text;
insert into sec_ctx select 'code', code from create_invite((select v::uuid from sec_ctx where k='biz'), 'Продавец', null, null, null);

-- 2. Перебор кодов: 9 неверных через peek_invite + 1 через worker_login = 10, дальше блок
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000d2', false);
do $$
declare real_code text := (select v from sec_ctx where k='code'); c text; i int := 0; n int; err text;
begin
  while i < 9 loop
    c := lpad(((real_code::int + 1 + i) % 1000000)::text, 6, '0');
    i := i + 1;
    select count(*) into n from peek_invite(c);
    if n <> 0 then raise exception 'wrong code % returned a business', c; end if;
  end loop;
  -- неверный код в worker_login — ошибка в поле error, не исключение
  select error into err from worker_login(lpad(((real_code::int + 500000) % 1000000)::text, 6, '0'), '1234');
  if err is distinct from 'invite_invalid_or_expired' then raise exception 'expected invite_invalid_or_expired, got %', err; end if;
  -- 11-я попытка (даже с верным кодом) — блок
  begin
    perform peek_invite(real_code);
    raise exception 'expected too_many_attempts';
  exception when others then
    if sqlerrm <> 'too_many_attempts' then raise; end if;
  end;
end $$;

-- 3. Блок касается только этой сессии: настоящий работник входит по верному коду
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000d3', false);
do $$
declare bid uuid; err text;
begin
  if (select count(*) from peek_invite((select v from sec_ctx where k='code'))) <> 1 then
    raise exception 'real worker cannot see invite';
  end if;
  select business_id, error into bid, err from worker_login((select v from sec_ctx where k='code'), '4321');
  if err is not null or bid <> (select v::uuid from sec_ctx where k='biz') then
    raise exception 'real worker login failed: %', err;
  end if;
end $$;

-- 4. Таблица попыток и служебные функции закрыты для клиента
do $$ begin
  perform 1 from code_attempts;
  raise exception 'code_attempts should be hidden';
exception when insufficient_privilege then null; end $$;
do $$ begin
  perform _record_code_attempt();
  raise exception '_record_code_attempt should not be callable';
exception when insufficient_privilege then null; end $$;

reset role;
\echo 'SECURITY CHECKS PASSED'
