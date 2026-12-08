-- One-time local setup. Run as a PostgreSQL superuser:
--   psql -U postgres -f scripts/setup-db.sql
-- Development credentials only; use real secrets somewhere else.
CREATE USER candidatehub WITH PASSWORD 'candidatehub';
CREATE DATABASE candidate_hub      OWNER candidatehub;
CREATE DATABASE candidate_hub_test OWNER candidatehub;
