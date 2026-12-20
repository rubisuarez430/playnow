-- =============================================================
-- V2 - Integrity, traceability, performance and security
-- =============================================================

CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- -------------------------------------------------------------
-- Dates independent of the session time zone (Colombia time)
-- -------------------------------------------------------------
ALTER TABLE users          ALTER COLUMN created_at   SET DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE products       ALTER COLUMN published_at SET DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE bids           ALTER COLUMN created_at   SET DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE notifications  ALTER COLUMN created_at   SET DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE ai_suggestions ALTER COLUMN created_at   SET DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE audit_log      ALTER COLUMN changed_at   SET DEFAULT (now() AT TIME ZONE 'America/Bogota');

-- -------------------------------------------------------------
-- Integrity rules enforced by the database
-- -------------------------------------------------------------
-- One account per email, ignoring upper and lower case
CREATE UNIQUE INDEX ux_users_email_lower ON users (LOWER(email));

-- A product can have only one active auction at a time
CREATE UNIQUE INDEX ux_auctions_one_active ON auctions (product_id) WHERE status = 'active';

-- Optimistic locking: two simultaneous bids cannot overwrite each other
ALTER TABLE auctions ADD COLUMN version INTEGER NOT NULL DEFAULT 0;

-- Last modification date of each row
ALTER TABLE users    ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE products ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota');
ALTER TABLE auctions ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota');

CREATE FUNCTION fn_set_updated_at() RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := now() AT TIME ZONE 'America/Bogota';
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
CREATE TRIGGER tr_products_updated_at BEFORE UPDATE ON products
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();
CREATE TRIGGER tr_auctions_updated_at BEFORE UPDATE ON auctions
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Logical delete: a deleted product is hidden but its auction and bid history is kept
ALTER TABLE products ADD COLUMN deleted_at TIMESTAMP;
CREATE INDEX ix_products_not_deleted ON products (published_at DESC) WHERE deleted_at IS NULL;

-- Second line of defense for bids: the database also checks the auction rules
CREATE FUNCTION fn_validate_bid() RETURNS TRIGGER AS $$
DECLARE
    a          RECORD;
    local_now  TIMESTAMP := now() AT TIME ZONE 'America/Bogota';
BEGIN
    IF current_setting('playnow.skip_bid_check', true) = 'on' THEN
        RETURN NEW;
    END IF;

    SELECT au.status, au.start_date, au.end_date, au.current_price, au.min_increment, p.seller_id
      INTO a
      FROM auctions au
      JOIN products p ON p.product_id = au.product_id
     WHERE au.auction_id = NEW.auction_id
       FOR UPDATE OF au;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'PLAYNOW: La subasta no existe.';
    END IF;
    IF a.status <> 'active' OR local_now < a.start_date OR local_now >= a.end_date THEN
        RAISE EXCEPTION 'PLAYNOW: La subasta no está abierta.';
    END IF;
    IF NEW.user_id = a.seller_id THEN
        RAISE EXCEPTION 'PLAYNOW: El vendedor no puede pujar por su propio producto.';
    END IF;
    IF NEW.amount < a.current_price + a.min_increment THEN
        RAISE EXCEPTION 'PLAYNOW: La puja debe ser igual o mayor a %.', a.current_price + a.min_increment;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_bids_validate BEFORE INSERT ON bids
    FOR EACH ROW EXECUTE FUNCTION fn_validate_bid();

-- -------------------------------------------------------------
-- Product images uploaded by the sellers
-- -------------------------------------------------------------
CREATE TABLE product_images (
    product_id    INTEGER     PRIMARY KEY,
    content_type  VARCHAR(30) NOT NULL,
    data          BYTEA       NOT NULL,
    size_bytes    INTEGER     NOT NULL,
    updated_at    TIMESTAMP   NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota'),
    CONSTRAINT fk_images_product FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE,
    CONSTRAINT ck_images_type CHECK (content_type IN ('image/jpeg', 'image/png', 'image/webp')),
    CONSTRAINT ck_images_size CHECK (size_bytes BETWEEN 1 AND 2097152)
);

-- -------------------------------------------------------------
-- Performance
-- -------------------------------------------------------------
-- Fast search by part of the product name (e.g. "bici" finds "Bicicleta")
CREATE INDEX ix_products_name_trgm ON products USING gin (UPPER(name) gin_trgm_ops);

-- Summary of every auction in one query
CREATE VIEW v_auction_summary AS
SELECT a.auction_id,
       p.product_id,
       p.name                                  AS product_name,
       s.first_name || ' ' || s.last_name      AS seller_name,
       a.status,
       a.start_date,
       a.end_date,
       a.current_price,
       COUNT(b.bid_id)                         AS bid_count,
       MAX(b.amount)                           AS highest_bid,
       w.first_name || ' ' || w.last_name      AS winner_name,
       p.deleted_at IS NOT NULL                AS product_deleted
  FROM auctions a
  JOIN products p ON p.product_id = a.product_id
  JOIN users s    ON s.user_id = p.seller_id
  LEFT JOIN bids b  ON b.auction_id = a.auction_id
  LEFT JOIN users w ON w.user_id = a.winner_id
 GROUP BY a.auction_id, p.product_id, s.user_id, w.user_id;

-- -------------------------------------------------------------
-- Audit log: application user, protection and archive
-- -------------------------------------------------------------
ALTER TABLE audit_log ADD COLUMN app_user_id INTEGER;
ALTER TABLE audit_log ADD COLUMN source VARCHAR(20) NOT NULL DEFAULT 'database';
CREATE INDEX ix_audit_date ON audit_log (changed_at DESC, audit_id DESC);

-- The trigger runs with the owner's rights (SECURITY DEFINER), so the application
-- role does not need permission to write the audit table.
CREATE OR REPLACE FUNCTION fn_audit_changes() RETURNS TRIGGER
SECURITY DEFINER SET search_path = public AS $$
DECLARE
    old_row JSONB;
    new_row JSONB;
BEGIN
    IF TG_OP IN ('UPDATE', 'DELETE') THEN
        old_row := to_jsonb(OLD) - 'password_hash' - 'updated_at' - 'version';
    END IF;
    IF TG_OP IN ('INSERT', 'UPDATE') THEN
        new_row := to_jsonb(NEW) - 'password_hash' - 'updated_at' - 'version';
    END IF;
    -- An UPDATE that changes nothing relevant is not recorded
    IF TG_OP = 'UPDATE' AND old_row = new_row THEN
        RETURN NEW;
    END IF;
    INSERT INTO audit_log (table_name, operation, record_id, old_data, new_data, app_user_id, source)
    VALUES (TG_TABLE_NAME, TG_OP,
            (COALESCE(new_row, old_row) ->> TG_ARGV[0])::INTEGER,
            old_row, new_row,
            NULLIF(current_setting('playnow.user_id', true), '')::INTEGER,
            COALESCE(NULLIF(current_setting('playnow.source', true), ''), 'database'));
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

-- Nobody can modify or delete audit rows (only the archive function can move them)
CREATE FUNCTION fn_protect_audit_log() RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'DELETE' AND current_setting('playnow.archiving', true) = 'on' THEN
        RETURN OLD;
    END IF;
    RAISE EXCEPTION 'PLAYNOW: El registro de auditoría es de solo lectura.';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_audit_log_protect BEFORE UPDATE OR DELETE ON audit_log
    FOR EACH ROW EXECUTE FUNCTION fn_protect_audit_log();
CREATE TRIGGER tr_audit_log_no_truncate BEFORE TRUNCATE ON audit_log
    FOR EACH STATEMENT EXECUTE FUNCTION fn_protect_audit_log();

-- Old audit rows are moved to an archive table so the main table stays small
CREATE TABLE audit_log_archive (
    audit_id    BIGINT       PRIMARY KEY,
    table_name  VARCHAR(50)  NOT NULL,
    operation   VARCHAR(10)  NOT NULL,
    record_id   INTEGER,
    old_data    JSONB,
    new_data    JSONB,
    db_user     VARCHAR(100) NOT NULL,
    changed_at  TIMESTAMP    NOT NULL,
    app_user_id INTEGER,
    source      VARCHAR(20)  NOT NULL,
    archived_at TIMESTAMP    NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota')
);

CREATE FUNCTION fn_archive_audit_log(p_days INTEGER) RETURNS INTEGER
SECURITY DEFINER SET search_path = public AS $$
DECLARE
    moved INTEGER;
BEGIN
    IF p_days < 30 THEN
        RAISE EXCEPTION 'PLAYNOW: Se deben conservar al menos 30 días de auditoría.';
    END IF;
    PERFORM set_config('playnow.archiving', 'on', true);
    WITH old_rows AS (
        DELETE FROM audit_log
         WHERE changed_at < (now() AT TIME ZONE 'America/Bogota') - make_interval(days => p_days)
        RETURNING audit_id, table_name, operation, record_id, old_data, new_data,
                  db_user, changed_at, app_user_id, source
    )
    INSERT INTO audit_log_archive (audit_id, table_name, operation, record_id, old_data, new_data,
                                   db_user, changed_at, app_user_id, source)
    SELECT * FROM old_rows;
    GET DIAGNOSTICS moved = ROW_COUNT;
    PERFORM set_config('playnow.archiving', 'off', true);
    RETURN moved;
END;
$$ LANGUAGE plpgsql;

-- -------------------------------------------------------------
-- Least privilege: if the application role exists (see
-- database/security/app_role.sql), it may only read and write data.
-- -------------------------------------------------------------
REVOKE ALL ON audit_log, audit_log_archive FROM PUBLIC;

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'playnow_app') THEN
        GRANT SELECT, INSERT, UPDATE, DELETE
              ON users, products, auctions, bids, notifications, ai_suggestions, product_images
              TO playnow_app;
        GRANT SELECT ON audit_log, v_auction_summary TO playnow_app;
        GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO playnow_app;
        GRANT EXECUTE ON FUNCTION fn_archive_audit_log(INTEGER) TO playnow_app;
    END IF;
END
$$;
