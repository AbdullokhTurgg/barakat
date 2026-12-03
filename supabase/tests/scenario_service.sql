-- Сценарий «Мастерская «Мотор»»: услуга «Замена масла» (экран P5).
-- Ожидаем: итого 3 050 (масло 2 400 + фильтр 350 + работа 300), со склада −4 л масла и −1 фильтр.
\set QUIET on
\pset footer off
reset role;
insert into auth.users (id, email) values ('00000000-0000-0000-0000-0000000000c1', 'motor@example.com');
set role authenticated;
select set_config('request.jwt.claim.sub', '00000000-0000-0000-0000-0000000000c1', false);
create temp table s_ctx (k text primary key, v uuid);
insert into s_ctx select 'biz', create_business('Мастерская «Мотор»', 'service', 'Ош', 'Мастер');
insert into items(business_id, name, kind, category, base_unit, purchase_unit_name, purchase_unit_size, sale_unit_name, sale_unit_size, retail_price)
select v, 'Mobil 5W-30', 'goods', 'Моторное масло', 'ml', 'канистра 4 л', 4000, 'л', 1000, 600 from s_ctx where k='biz';
insert into items(business_id, name, kind, category, base_unit, sale_unit_name, retail_price)
select v, 'Фильтр Hyundai/Kia', 'goods', 'Масляный фильтр', 'pcs', 'шт', 350 from s_ctx where k='biz';
insert into items(business_id, name, kind, base_unit, sale_unit_name, retail_price)
select v, 'Замена масла', 'service', 'pcs', 'раз', 300 from s_ctx where k='biz';
insert into s_ctx select 'oil', id from items where name='Mobil 5W-30';
insert into s_ctx select 'filter', id from items where name='Фильтр Hyundai/Kia';
insert into s_ctx select 'svc', id from items where name='Замена масла';
insert into recipe_lines(business_id, item_id, component_id, qty, note)
select (select v from s_ctx where k='biz'), (select v from s_ctx where k='svc'), (select v from s_ctx where k='oil'), 4000, 'марку выбирает мастер';
insert into recipe_lines(business_id, item_id, component_id, qty)
select (select v from s_ctx where k='biz'), (select v from s_ctx where k='svc'), (select v from s_ctx where k='filter'), 1;
select create_operation(jsonb_build_object('business_id',(select v from s_ctx where k='biz'),'type','receipt',
  'lines', jsonb_build_array(
    jsonb_build_object('item_id',(select v from s_ctx where k='oil'),'qty',40000,'unit_price',1800),
    jsonb_build_object('item_id',(select v from s_ctx where k='filter'),'qty',10,'amount',2300)))) is not null as receipt_ok;
select create_operation(jsonb_build_object('business_id',(select v from s_ctx where k='biz'),'type','service',
  'lines', jsonb_build_array(
    jsonb_build_object('item_id',(select v from s_ctx where k='oil'),'qty',4000),
    jsonb_build_object('item_id',(select v from s_ctx where k='filter'),'qty',1),
    jsonb_build_object('item_id',(select v from s_ctx where k='svc'),'qty',1)))) is not null as service_ok;
\echo '--- P5: итого 3050; масло 36 л, фильтров 9'
select total_amount from operations where type='service';
select name, qty from get_stock((select v from s_ctx where k='biz'));
select revenue, cogs, revenue - cogs as gross from day_summary((select v from s_ctx where k='biz'), biz_today((select v from s_ctx where k='biz')));
\echo 'SERVICE CHECKS PASSED'
