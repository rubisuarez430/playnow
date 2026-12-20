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
