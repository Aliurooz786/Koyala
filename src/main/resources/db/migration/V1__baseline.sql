-- V1__baseline.sql
-- Koyala M0: schema baseline. Business tables begin in M1+.
-- Optional UUID helper for later migrations.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

COMMENT ON SCHEMA public IS 'Koyala MVP schema — Module M0 baseline';
