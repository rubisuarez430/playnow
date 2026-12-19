-- =============================================================
-- PlayNow - Online auction platform
-- PostgreSQL database script (schema, audit log and sample data)
-- =============================================================
-- Sample data dates are relative to NOW(), so auctions are active
-- whenever the script is loaded. Times are stored in Colombia time.
SET TIME ZONE 'America/Bogota';

DROP TABLE IF EXISTS audit_log CASCADE;
DROP TABLE IF EXISTS ai_suggestions CASCADE;
DROP TABLE IF EXISTS notifications CASCADE;
DROP TABLE IF EXISTS bids CASCADE;
DROP TABLE IF EXISTS auctions CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP FUNCTION IF EXISTS fn_audit_changes() CASCADE;

-- Tables of the previous schema version (Spanish names), no longer used
DROP TABLE IF EXISTS sugerencia_ia, notificacion, puja, subasta, producto, usuario CASCADE;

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

-- -------------------------------------------------------------
-- Sample data (password for every user: 123456, BCrypt hash)
-- -------------------------------------------------------------
INSERT INTO users (first_name, last_name, email, password_hash, birth_date, role, blocked) VALUES
('Laura', 'Mendoza', 'laura.mendoza@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1998-04-12', 'admin', FALSE),
('Andrés', 'Rojas', 'andres.rojas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2000-09-03', 'client', FALSE),
('Camila', 'Vargas', 'camila.vargas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2002-01-25', 'client', FALSE),
('Diego', 'Castro', 'diego.castro@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1995-11-30', 'client', FALSE),
('Valentina', 'Ortiz', 'valentina.ortiz@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1999-06-18', 'client', TRUE);

INSERT INTO products (name, description, starting_price, image_url, category, seller_id, published_at) VALUES
('Bicicleta de montaña', 'Rin 29, marco de aluminio, cambios Shimano de 21 velocidades. Poco uso, siempre guardada bajo techo.', 850000.00, 'https://playnow.local/img/bicicleta.jpg', 'sports', 2, NOW() - INTERVAL '3 days'),
('Consola de videojuegos', 'Incluye dos controles inalámbricos y tres juegos físicos. Funciona perfectamente.', 1200000.00, 'https://playnow.local/img/consola.jpg', 'technology', 3, NOW() - INTERVAL '10 days'),
('Reloj de bolsillo antiguo', 'Reloj de colección de los años 50, mecanismo de cuerda revisado y funcionando.', 300000.00, 'https://playnow.local/img/reloj.jpg', 'collectibles', 2, NOW() - INTERVAL '1 day'),
('Lámpara de pie nórdica', 'Base de madera natural y pantalla de lino. Ideal para sala o estudio.', 180000.00, 'https://playnow.local/img/lampara.jpg', 'home', 4, NOW() - INTERVAL '2 days'),
('Chaqueta de cuero', 'Talla M, cuero genuino color café, forro interior acolchado.', 250000.00, 'https://playnow.local/img/chaqueta.jpg', 'fashion', 3, NOW() - INTERVAL '1 day'),
('Cuadro al óleo', 'Paisaje de los Andes pintado a mano, 60 x 80 cm, con marco de madera.', 420000.00, 'https://playnow.local/img/cuadro.jpg', 'art', 4, NOW() - INTERVAL '1 day'),
('Audífonos inalámbricos', 'Cancelación de ruido, 30 horas de batería, con estuche de carga.', 320000.00, 'https://playnow.local/img/audifonos.jpg', 'technology', 2, NOW() - INTERVAL '6 hours');

INSERT INTO auctions (product_id, start_date, end_date, min_increment, current_price, status, winner_id) VALUES
(1, NOW() - INTERVAL '1 day',   NOW() + INTERVAL '2 days 5 hours', 20000.00,  890000.00, 'active', NULL),
(2, NOW() - INTERVAL '8 days',  NOW() - INTERVAL '2 days',         50000.00, 1300000.00, 'finished', 4),
(3, NOW() - INTERVAL '2 hours', NOW() + INTERVAL '4 days',         10000.00,  300000.00, 'active', NULL),
(4, NOW() - INTERVAL '1 day',   NOW() + INTERVAL '50 minutes',     10000.00,  210000.00, 'active', NULL),
(5, NOW() - INTERVAL '3 hours', NOW() + INTERVAL '1 day 3 hours',  15000.00,  265000.00, 'active', NULL),
(6, NOW() - INTERVAL '5 hours', NOW() + INTERVAL '6 days',         25000.00,  420000.00, 'active', NULL);

INSERT INTO bids (auction_id, user_id, amount, created_at) VALUES
(1, 3,  870000.00, NOW() - INTERVAL '20 hours'),
(1, 4,  890000.00, NOW() - INTERVAL '3 hours'),
(2, 2, 1250000.00, NOW() - INTERVAL '5 days'),
(2, 4, 1300000.00, NOW() - INTERVAL '3 days'),
(4, 2,  200000.00, NOW() - INTERVAL '10 hours'),
(4, 3,  210000.00, NOW() - INTERVAL '2 hours'),
(5, 4,  265000.00, NOW() - INTERVAL '1 hour');

INSERT INTO notifications (user_id, type, message, created_at, is_read) VALUES
(2, 'outbid', 'Tu puja en "Lámpara de pie nórdica" fue superada.', NOW() - INTERVAL '2 hours', FALSE),
(2, 'auction_finished', 'La subasta de "Consola de videojuegos" finalizó. No fuiste el ganador.', NOW() - INTERVAL '2 days', TRUE),
(2, 'new_bid', 'Recibiste una puja de $890.000 en "Bicicleta de montaña".', NOW() - INTERVAL '3 hours', FALSE),
(3, 'outbid', 'Tu puja en "Bicicleta de montaña" fue superada.', NOW() - INTERVAL '3 hours', FALSE),
(4, 'auction_won', '¡Ganaste la subasta de "Consola de videojuegos"!', NOW() - INTERVAL '2 days', TRUE);

INSERT INTO ai_suggestions (user_id, product_id, reason) VALUES
(2, 6, 'Te gustan los artículos de colección y arte.'),
(2, 5, 'Popular entre usuarios con tus intereses.'),
(3, 3, 'Has participado en subastas de artículos de colección.'),
(4, 1, 'Productos similares a tus últimas pujas.');
