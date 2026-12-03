#!/usr/bin/env bash
# Проверка схемы на локальном Postgres 15/16 без Supabase.
# Использование: PGHOST=/tmp PGPORT=5432 ./run_local.sh
set -euo pipefail
cd "$(dirname "$0")/.."
psql -q -c "drop database if exists barakat_test" -c "create database barakat_test"
psql -d barakat_test -v ON_ERROR_STOP=1 -q \
  -f tests/supabase_stub.sql \
  $(for m in migrations/*.sql; do printf -- "-f %s " "$m"; done) \
  -f tests/scenario_bakery.sql \
  -f tests/scenario_service.sql \
  -f tests/scenario_security.sql
