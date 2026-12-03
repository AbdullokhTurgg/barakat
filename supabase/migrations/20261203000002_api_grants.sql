-- =====================================================================
-- Barakat — явные права для Data API (PostgREST)
-- Новые проекты Supabase не выдают ролям anon/authenticated права на новые
-- таблицы автоматически. Без GRANT приложение не видит ни одной таблицы,
-- даже если политика RLS разрешает. Здесь — ровно то, что описано в
-- docs/06-backend.md §3; кто именно что видит, решает RLS (миграция init).
--   • anon — ничего: работник входит анонимной сессией, это роль authenticated.
--   • Запись операций, движений, погашений и журнала — только через RPC.
--   • members — права по колонкам уже выданы в init (pin_hash закрыт).
-- =====================================================================

revoke all on all tables in schema public from anon;

-- Свой профиль: язык, имя
grant select, insert, update on profiles to authenticated;

-- Бизнес: читают участники, меняет хозяин (создаётся только через create_business)
grant select, update on businesses to authenticated;

-- Позиции, рецепты, закупочные цены, расходы: читают по RLS, меняет хозяин
grant select, insert, update, delete on items, recipe_lines, item_costs, expenses to authenticated;

-- Клиенты: создаёт любой участник, меняет хозяин
grant select, insert, update on clients to authenticated;

-- Только чтение: запись — через RPC (create_operation, add_repayment …)
grant select on operations, operation_lines, stock_moves, repayments, change_log to authenticated;
