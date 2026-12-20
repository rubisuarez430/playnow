-- =============================================================
-- PlayNow - Application role with least privilege (optional)
-- Run once as the database owner. The password is passed as a
-- psql variable so it is never written in the repository:
--   psql "<owner connection string>" -v app_password='...' -f database/security/app_role.sql
-- In the Neon SQL Editor, replace :'app_password' with the password in quotes.
-- Then set DB_USER=playnow_app and DB_PASSWORD in Render, and keep the owner
-- credentials only in DB_MIGRATION_USER / DB_MIGRATION_PASSWORD.
-- =============================================================
CREATE ROLE playnow_app LOGIN PASSWORD :'app_password';

GRANT CONNECT ON DATABASE neondb TO playnow_app;
GRANT USAGE ON SCHEMA public TO playnow_app;

-- Data only: no CREATE, DROP, ALTER or TRUNCATE
GRANT SELECT, INSERT, UPDATE, DELETE
      ON users, products, auctions, bids, notifications, ai_suggestions, product_images
      TO playnow_app;
GRANT SELECT ON audit_log, v_auction_summary, schema_history TO playnow_app;
GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO playnow_app;
GRANT EXECUTE ON FUNCTION fn_archive_audit_log(INTEGER) TO playnow_app;

-- The audit log can only be read: the triggers write it with the owner's rights
REVOKE INSERT, UPDATE, DELETE, TRUNCATE ON audit_log, audit_log_archive FROM playnow_app;
