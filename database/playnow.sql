-- =============================================================
-- PlayNow - Online auction platform
-- Complete PostgreSQL script: schema, audit log, rules and sample data
-- =============================================================
-- GENERATED FILE: do not edit it by hand. It is built from
-- backend/src/main/resources/db/migration with tools/build_db_script.py
--
-- WARNING: it deletes the PlayNow tables and creates them again.
-- The application also creates and updates the database by itself
-- (migrations), so this script is only needed to start from zero.
-- Sample data dates are relative to now(), so auctions are active
-- whenever the script is loaded. Times are stored in Colombia time.
SET TIME ZONE 'America/Bogota';

DROP VIEW IF EXISTS v_auction_summary CASCADE;
DROP TABLE IF EXISTS schema_history, audit_log_archive, audit_log, product_images, ai_suggestions,
    notifications, bids, auctions, products, users CASCADE;
DROP FUNCTION IF EXISTS fn_audit_changes(), fn_set_updated_at(), fn_validate_bid(),
    fn_protect_audit_log(), fn_archive_audit_log(integer) CASCADE;

-- Tables of the previous schema version (Spanish names), no longer used
DROP TABLE IF EXISTS sugerencia_ia, notificacion, puja, subasta, producto, usuario CASCADE;

-- >>>>> Migration V1__baseline_schema.sql
-- =============================================================
-- V1 - Baseline schema: tables, indexes and audit log
-- =============================================================
-- -------------------------------------------------------------
-- Tables
-- -------------------------------------------------------------
CREATE TABLE users (
    user_id        INTEGER      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name     VARCHAR(100) NOT NULL,
    last_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    birth_date     DATE         NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'client',
    blocked        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('admin', 'client'))
);

CREATE TABLE products (
    product_id      INTEGER        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name            VARCHAR(150)   NOT NULL,
    description     TEXT           NOT NULL,
    starting_price  NUMERIC(10, 2) NOT NULL,
    image_url       VARCHAR(255)   NOT NULL,
    category        VARCHAR(30)    NOT NULL DEFAULT 'other',
    seller_id       INTEGER        NOT NULL,
    published_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_seller FOREIGN KEY (seller_id) REFERENCES users (user_id),
    CONSTRAINT ck_products_price CHECK (starting_price > 0),
    CONSTRAINT ck_products_category CHECK (category IN
        ('sports', 'technology', 'collectibles', 'home', 'fashion', 'art', 'other'))
);

CREATE TABLE auctions (
    auction_id     INTEGER        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id     INTEGER        NOT NULL,
    start_date     TIMESTAMP      NOT NULL,
    end_date       TIMESTAMP      NOT NULL,
    min_increment  NUMERIC(10, 2) NOT NULL,
    current_price  NUMERIC(10, 2) NOT NULL,
    status         VARCHAR(20)    NOT NULL DEFAULT 'active',
    winner_id      INTEGER,
    CONSTRAINT fk_auctions_product FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE,
    CONSTRAINT fk_auctions_winner FOREIGN KEY (winner_id) REFERENCES users (user_id),
    CONSTRAINT ck_auctions_dates CHECK (end_date > start_date),
    CONSTRAINT ck_auctions_increment CHECK (min_increment > 0),
    CONSTRAINT ck_auctions_status CHECK (status IN ('active', 'finished'))
);

CREATE TABLE bids (
    bid_id      INTEGER        GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    auction_id  INTEGER        NOT NULL,
    user_id     INTEGER        NOT NULL,
    amount      NUMERIC(10, 2) NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bids_auction FOREIGN KEY (auction_id) REFERENCES auctions (auction_id) ON DELETE CASCADE,
    CONSTRAINT fk_bids_user FOREIGN KEY (user_id) REFERENCES users (user_id),
    CONSTRAINT ck_bids_amount CHECK (amount > 0)
);

CREATE TABLE notifications (
    notification_id  INTEGER     GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          INTEGER     NOT NULL,
    type             VARCHAR(30) NOT NULL,
    message          TEXT        NOT NULL,
    created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_read          BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT ck_notifications_type CHECK (type IN ('outbid', 'new_bid', 'auction_won', 'auction_finished'))
);

CREATE TABLE ai_suggestions (
    suggestion_id  INTEGER      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id        INTEGER      NOT NULL,
    product_id     INTEGER      NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reason         VARCHAR(255),
    CONSTRAINT fk_suggestions_user FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_suggestions_product FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE
);

-- Indexes for the most frequent queries
CREATE INDEX ix_products_seller ON products (seller_id);
CREATE INDEX ix_auctions_status_end ON auctions (status, end_date);
CREATE INDEX ix_bids_auction_amount ON bids (auction_id, amount DESC);
CREATE INDEX ix_notifications_user ON notifications (user_id, is_read);

-- -------------------------------------------------------------
-- Audit log: every INSERT, UPDATE and DELETE on the main tables
-- is recorded automatically by a trigger.
-- -------------------------------------------------------------
CREATE TABLE audit_log (
    audit_id    BIGINT      GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    table_name  VARCHAR(50) NOT NULL,
    operation   VARCHAR(10) NOT NULL,
    record_id   INTEGER,
    old_data    JSONB,
    new_data    JSONB,
    db_user     VARCHAR(100) NOT NULL DEFAULT CURRENT_USER,
    changed_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_audit_operation CHECK (operation IN ('INSERT', 'UPDATE', 'DELETE'))
);

CREATE INDEX ix_audit_table_date ON audit_log (table_name, changed_at DESC);

-- The password hash is never copied into the audit log.
CREATE FUNCTION fn_audit_changes() RETURNS TRIGGER AS $$
DECLARE
    old_row JSONB;
    new_row JSONB;
BEGIN
    IF TG_OP IN ('UPDATE', 'DELETE') THEN
        old_row := to_jsonb(OLD) - 'password_hash';
    END IF;
    IF TG_OP IN ('INSERT', 'UPDATE') THEN
        new_row := to_jsonb(NEW) - 'password_hash';
    END IF;
    -- An UPDATE that changes nothing (besides the password) is not recorded
    IF TG_OP = 'UPDATE' AND old_row = new_row THEN
        RETURN NEW;
    END IF;
    INSERT INTO audit_log (table_name, operation, record_id, old_data, new_data)
    VALUES (TG_TABLE_NAME, TG_OP,
            (COALESCE(new_row, old_row) ->> TG_ARGV[0])::INTEGER,
            old_row, new_row);
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_audit_users AFTER INSERT OR UPDATE OR DELETE ON users
    FOR EACH ROW EXECUTE FUNCTION fn_audit_changes('user_id');
CREATE TRIGGER tr_audit_products AFTER INSERT OR UPDATE OR DELETE ON products
    FOR EACH ROW EXECUTE FUNCTION fn_audit_changes('product_id');
CREATE TRIGGER tr_audit_auctions AFTER INSERT OR UPDATE OR DELETE ON auctions
    FOR EACH ROW EXECUTE FUNCTION fn_audit_changes('auction_id');
CREATE TRIGGER tr_audit_bids AFTER INSERT OR UPDATE OR DELETE ON bids
    FOR EACH ROW EXECUTE FUNCTION fn_audit_changes('bid_id');

-- >>>>> Migration V2__professional_improvements.sql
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

-- >>>>> Migration V3__sample_data.sql
-- =============================================================
-- V3 - Sample data (only on an empty database)
-- Password for every sample user: 123456 (BCrypt hash)
-- Dates are relative to the moment the data is loaded.
-- =============================================================
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM users) THEN
        RETURN;
    END IF;
    -- The sample bids are historical: skip the live bid validation
    PERFORM set_config('playnow.skip_bid_check', 'on', true);
    PERFORM set_config('playnow.source', 'seed', true);

    INSERT INTO users (first_name, last_name, email, password_hash, birth_date, role, blocked) VALUES
    ('Laura', 'Mendoza', 'laura.mendoza@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1998-04-12', 'admin', FALSE),
    ('Andrés', 'Rojas', 'andres.rojas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2000-09-03', 'client', FALSE),
    ('Camila', 'Vargas', 'camila.vargas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2002-01-25', 'client', FALSE),
    ('Diego', 'Castro', 'diego.castro@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1995-11-30', 'client', FALSE),
    ('Valentina', 'Ortiz', 'valentina.ortiz@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1999-06-18', 'client', TRUE);

    INSERT INTO products (name, description, starting_price, image_url, category, seller_id, published_at) VALUES
    ('Bicicleta de montaña', 'Rin 29, marco de aluminio, cambios Shimano de 21 velocidades. Poco uso, siempre guardada bajo techo.', 850000.00, 'https://playnow.local/img/bicicleta.jpg', 'sports', 2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 days'),
    ('Consola de videojuegos', 'Incluye dos controles inalámbricos y tres juegos físicos. Funciona perfectamente.', 1200000.00, 'https://playnow.local/img/consola.jpg', 'technology', 3, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '10 days'),
    ('Reloj de bolsillo antiguo', 'Reloj de colección de los años 50, mecanismo de cuerda revisado y funcionando.', 300000.00, 'https://playnow.local/img/reloj.jpg', 'collectibles', 2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day'),
    ('Lámpara de pie nórdica', 'Base de madera natural y pantalla de lino. Ideal para sala o estudio.', 180000.00, 'https://playnow.local/img/lampara.jpg', 'home', 4, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days'),
    ('Chaqueta de cuero', 'Talla M, cuero genuino color café, forro interior acolchado.', 250000.00, 'https://playnow.local/img/chaqueta.jpg', 'fashion', 3, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day'),
    ('Cuadro al óleo', 'Paisaje de los Andes pintado a mano, 60 x 80 cm, con marco de madera.', 420000.00, 'https://playnow.local/img/cuadro.jpg', 'art', 4, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day'),
    ('Audífonos inalámbricos', 'Cancelación de ruido, 30 horas de batería, con estuche de carga.', 320000.00, 'https://playnow.local/img/audifonos.jpg', 'technology', 2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '6 hours');

    INSERT INTO auctions (product_id, start_date, end_date, min_increment, current_price, status, winner_id) VALUES
    (1, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day',   (now() AT TIME ZONE 'America/Bogota') + INTERVAL '2 days 5 hours', 20000.00,  890000.00, 'active', NULL),
    (2, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '8 days',  (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days',         50000.00, 1300000.00, 'finished', 4),
    (3, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 hours', (now() AT TIME ZONE 'America/Bogota') + INTERVAL '4 days',         10000.00,  300000.00, 'active', NULL),
    (4, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 day',   (now() AT TIME ZONE 'America/Bogota') + INTERVAL '50 minutes',     10000.00,  210000.00, 'active', NULL),
    (5, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours', (now() AT TIME ZONE 'America/Bogota') + INTERVAL '1 day 3 hours',  15000.00,  265000.00, 'active', NULL),
    (6, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '5 hours', (now() AT TIME ZONE 'America/Bogota') + INTERVAL '6 days',         25000.00,  420000.00, 'active', NULL);

    INSERT INTO bids (auction_id, user_id, amount, created_at) VALUES
    (1, 3,  870000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '20 hours'),
    (1, 4,  890000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours'),
    (2, 2, 1250000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '5 days'),
    (2, 4, 1300000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 days'),
    (4, 2,  200000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '10 hours'),
    (4, 3,  210000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 hours'),
    (5, 4,  265000.00, (now() AT TIME ZONE 'America/Bogota') - INTERVAL '1 hour');

    INSERT INTO notifications (user_id, type, message, created_at, is_read) VALUES
    (2, 'outbid', 'Tu puja en "Lámpara de pie nórdica" fue superada.', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 hours', FALSE),
    (2, 'auction_finished', 'La subasta de "Consola de videojuegos" finalizó. No fuiste el ganador.', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days', TRUE),
    (2, 'new_bid', 'Recibiste una puja de $890.000 en "Bicicleta de montaña".', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours', FALSE),
    (3, 'outbid', 'Tu puja en "Bicicleta de montaña" fue superada.', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '3 hours', FALSE),
    (4, 'auction_won', '¡Ganaste la subasta de "Consola de videojuegos"!', (now() AT TIME ZONE 'America/Bogota') - INTERVAL '2 days', TRUE);

    INSERT INTO ai_suggestions (user_id, product_id, reason) VALUES
    (2, 6, 'Te gustan los artículos de colección y arte.'),
    (2, 5, 'Popular entre usuarios con tus intereses.'),
    (3, 3, 'Has participado en subastas de artículos de colección.'),
    (4, 1, 'Productos similares a tus últimas pujas.');

    PERFORM set_config('playnow.skip_bid_check', 'off', true);
END
$$;

-- =============================================================
-- Migration history (the application reads it when it starts)
-- =============================================================
CREATE TABLE schema_history (
    version      INTEGER      PRIMARY KEY,
    description  VARCHAR(200) NOT NULL,
    checksum     BIGINT       NOT NULL,
    type         VARCHAR(20)  NOT NULL,
    installed_at TIMESTAMP    NOT NULL DEFAULT (now() AT TIME ZONE 'America/Bogota')
);
INSERT INTO schema_history (version, description, checksum, type) VALUES
    (1, 'baseline schema', 2312746298, 'applied'),
    (2, 'professional improvements', 994577365, 'applied'),
    (3, 'sample data', 368082112, 'applied');
