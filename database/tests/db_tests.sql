-- =============================================================
-- PlayNow - Database tests (run on a database with the sample data)
-- Every test raises an exception when it fails. Nothing is saved:
-- the whole script runs inside a transaction that is rolled back.
--   psql -v ON_ERROR_STOP=1 -d playnow -f database/tests/db_tests.sql
-- =============================================================
\set ON_ERROR_STOP on
BEGIN;
SET LOCAL client_min_messages = notice;

-- Helper: an open auction of another seller for user 3 (Camila)
CREATE TEMP TABLE t_ctx ON COMMIT DROP AS
SELECT a.auction_id, a.current_price, a.min_increment, p.seller_id, p.product_id
  FROM auctions a JOIN products p ON p.product_id = a.product_id
 WHERE a.status = 'active'
   AND (now() AT TIME ZONE 'America/Bogota') BETWEEN a.start_date AND a.end_date
   AND p.seller_id <> 3
 ORDER BY a.auction_id LIMIT 1;

DO $$
BEGIN
    INSERT INTO users (first_name, last_name, email, password_hash, birth_date)
    VALUES ('Test', 'Upper', 'ANDRES.ROJAS@correo.com', 'x', '2000-01-01');
    RAISE EXCEPTION 'FAIL 1: a duplicated email with other case was accepted';
EXCEPTION WHEN unique_violation THEN
    RAISE NOTICE 'OK 1  unique email ignoring case';
END $$;

DO $$
DECLARE c t_ctx%ROWTYPE;
BEGIN
    SELECT * INTO c FROM t_ctx;
    INSERT INTO auctions (product_id, start_date, end_date, min_increment, current_price, status)
    VALUES (c.product_id, now(), now() + INTERVAL '2 days', 1000, 1000, 'active');
    RAISE EXCEPTION 'FAIL 2: a second active auction was accepted';
EXCEPTION WHEN unique_violation THEN
    RAISE NOTICE 'OK 2  one active auction per product';
END $$;

DO $$
DECLARE c t_ctx%ROWTYPE;
BEGIN
    SELECT * INTO c FROM t_ctx;
    BEGIN
        INSERT INTO bids (auction_id, user_id, amount) VALUES (c.auction_id, 3, c.current_price);
        RAISE EXCEPTION 'FAIL 3a: a bid below the minimum was accepted';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    BEGIN
        INSERT INTO bids (auction_id, user_id, amount) VALUES (c.auction_id, c.seller_id, c.current_price + c.min_increment);
        RAISE EXCEPTION 'FAIL 3b: the seller could bid';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    BEGIN
        INSERT INTO bids (auction_id, user_id, amount)
        SELECT auction_id, 3, current_price + 999999 FROM auctions WHERE status = 'finished' LIMIT 1;
        RAISE EXCEPTION 'FAIL 3c: a bid on a finished auction was accepted';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    INSERT INTO bids (auction_id, user_id, amount) VALUES (c.auction_id, 3, c.current_price + c.min_increment);
    RAISE NOTICE 'OK 3  bid trigger: minimum amount, seller and closed auction rules';
END $$;

DO $$
DECLARE before_ts TIMESTAMP; after_ts TIMESTAMP;
BEGIN
    UPDATE users SET updated_at = '2000-01-01' WHERE user_id = 2;
    SELECT updated_at INTO before_ts FROM users WHERE user_id = 2;
    IF before_ts = '2000-01-01' THEN
        RAISE NOTICE '      (updated_at is set by the trigger on every update)';
    END IF;
    UPDATE users SET first_name = 'Andrés' WHERE user_id = 2;
    SELECT updated_at INTO after_ts FROM users WHERE user_id = 2;
    IF after_ts < (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 minute' THEN
        RAISE EXCEPTION 'FAIL 4: updated_at was not refreshed';
    END IF;
    RAISE NOTICE 'OK 4  updated_at refreshed by trigger';
END $$;

DO $$
DECLARE n_before INTEGER; n_after INTEGER; r audit_log%ROWTYPE;
BEGIN
    PERFORM set_config('playnow.user_id', '1', true);
    PERFORM set_config('playnow.source', 'api', true);
    UPDATE users SET blocked = NOT blocked, password_hash = 'changed' WHERE user_id = 4;
    SELECT * INTO r FROM audit_log WHERE table_name = 'users' AND record_id = 4 ORDER BY audit_id DESC LIMIT 1;
    IF r.app_user_id IS DISTINCT FROM 1 OR r.source <> 'api' THEN
        RAISE EXCEPTION 'FAIL 5a: application user not recorded (%, %)', r.app_user_id, r.source;
    END IF;
    IF r.new_data ? 'password_hash' OR r.old_data ? 'password_hash' THEN
        RAISE EXCEPTION 'FAIL 5b: the password hash reached the audit log';
    END IF;
    SELECT count(*) INTO n_before FROM audit_log;
    UPDATE users SET password_hash = 'only-password' WHERE user_id = 4;
    SELECT count(*) INTO n_after FROM audit_log;
    IF n_after <> n_before THEN
        RAISE EXCEPTION 'FAIL 5c: a password-only update was audited';
    END IF;
    RAISE NOTICE 'OK 5  audit records the app user, hides the password and skips empty updates';
END $$;

DO $$
BEGIN
    BEGIN
        UPDATE audit_log SET operation = 'DELETE' WHERE audit_id = (SELECT min(audit_id) FROM audit_log);
        RAISE EXCEPTION 'FAIL 6a: an audit row was modified';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    BEGIN
        DELETE FROM audit_log WHERE audit_id = (SELECT min(audit_id) FROM audit_log);
        RAISE EXCEPTION 'FAIL 6b: an audit row was deleted';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    BEGIN
        TRUNCATE audit_log;
        RAISE EXCEPTION 'FAIL 6c: the audit log was truncated';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    RAISE NOTICE 'OK 6  audit log is read-only';
END $$;

DO $$
DECLARE moved INTEGER; archived INTEGER;
BEGIN
    INSERT INTO audit_log (table_name, operation, record_id, changed_at)
    VALUES ('users', 'UPDATE', 1, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '400 days');
    moved := fn_archive_audit_log(365);
    SELECT count(*) INTO archived FROM audit_log_archive;
    IF moved < 1 OR archived < 1 THEN
        RAISE EXCEPTION 'FAIL 7: old audit rows were not archived';
    END IF;
    BEGIN
        PERFORM fn_archive_audit_log(5);
        RAISE EXCEPTION 'FAIL 7b: archiving with less than 30 days was allowed';
    EXCEPTION WHEN raise_exception THEN
        IF SQLERRM NOT LIKE 'PLAYNOW:%' THEN RAISE; END IF;
    END;
    RAISE NOTICE 'OK 7  archive moves rows older than the retention period';
END $$;

DO $$
DECLARE n INTEGER;
BEGIN
    SELECT count(*) INTO n FROM v_auction_summary WHERE bid_count > 0;
    IF n = 0 THEN
        RAISE EXCEPTION 'FAIL 8: the auction summary view returned no bids';
    END IF;
    RAISE NOTICE 'OK 8  auction summary view';
END $$;

DO $$
BEGIN
    INSERT INTO product_images (product_id, content_type, data, size_bytes)
    VALUES (1, 'application/pdf', '\x00', 1);
    RAISE EXCEPTION 'FAIL 9: an invalid image type was accepted';
EXCEPTION WHEN check_violation THEN
    RAISE NOTICE 'OK 9  image type and size constraints';
END $$;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_indexes WHERE indexname = 'ix_products_name_trgm') THEN
        RAISE EXCEPTION 'FAIL 10: trigram index missing';
    END IF;
    IF (SELECT count(*) FROM products WHERE deleted_at IS NULL) = 0 THEN
        RAISE EXCEPTION 'FAIL 10b: no visible products';
    END IF;
    RAISE NOTICE 'OK 10 search index and logical delete column';
END $$;

ROLLBACK;
\echo 'All database tests passed.'
