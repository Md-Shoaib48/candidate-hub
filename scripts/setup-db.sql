-- One-time local setup. Run as a PostgreSQL superuser:
--   psql -U postgres -f scripts/setup-db.sql
-- Development credentials only; use real secrets somewhere else.
CREATE USER candidatehub WITH PASSWORD 'candidatehub';
CREATE DATABASE candidate_hub      OWNER candidatehub;
CREATE DATABASE candidate_hub_test OWNER candidatehub;


-- Dummy user with username `recruiter@chub.com` and password `recruiter` to directly generate the JWT token
INSERT INTO users (password, role, username)
SELECT '$2a$10$Ji2BjZ3Qh.Xu4vedGxBo5um96aAQrsLrgaQB8j5S3ThPSgXoRbj56',
       'RECRUITER',
       'recruiter@chub.com'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE username = 'recruiter@chub.com'
);

