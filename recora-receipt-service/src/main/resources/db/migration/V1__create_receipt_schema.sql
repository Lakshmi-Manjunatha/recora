CREATE SEQUENCE merchant_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE merchants
(
    id         BIGINT PRIMARY KEY    DEFAULT nextval('merchant_id_seq'),

    name       VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER SEQUENCE merchant_id_seq OWNED BY merchants.id;

CREATE UNIQUE INDEX idx_merchants_name ON merchants (LOWER(name));

CREATE SEQUENCE category_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE categories
(
    id         BIGINT PRIMARY KEY          DEFAULT nextval('category_id_seq'),

    name       VARCHAR(100)       NOT NULL,

    code       VARCHAR(50) UNIQUE NOT NULL,

    created_at TIMESTAMPTZ        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ        NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER SEQUENCE category_id_seq OWNED BY categories.id;

CREATE SEQUENCE receipt_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE receipts
(
    id             BIGINT PRIMARY KEY      DEFAULT nextval('receipt_id_seq'),

    merchant_id    BIGINT         NOT NULL,

    user_id        BIGINT         NOT NULL,

    receipt_number VARCHAR(255),

    purchase_date  DATE           NOT NULL,

    currency       VARCHAR(3)     NOT NULL DEFAULT 'GBP',

    total_amount   NUMERIC(15, 2) NOT NULL,

    total_discount NUMERIC(15, 2) NOT NULL DEFAULT 0,

    created_at     TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_receipts_merchant
        FOREIGN KEY (merchant_id) REFERENCES merchants (id)
);

ALTER SEQUENCE receipt_id_seq OWNED BY receipts.id;

CREATE INDEX idx_receipts_user_purchase_date
    ON receipts (user_id, purchase_date);

CREATE INDEX idx_receipts_merchant_id
    ON receipts (merchant_id);

CREATE SEQUENCE receipt_line_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE receipt_lines
(
    id               BIGINT PRIMARY KEY      DEFAULT nextval('receipt_line_id_seq'),

    receipt_id       BIGINT         NOT NULL,

    category_id      BIGINT         NOT NULL,

    line_number      INTEGER        NOT NULL,

    item_description VARCHAR(500)   NOT NULL,

    line_type        VARCHAR(20)    NOT NULL DEFAULT 'ITEM',

    quantity         NUMERIC(12, 3),

    line_amount      NUMERIC(15, 2) NOT NULL,

    created_at       TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_receipt_lines_receipt
        FOREIGN KEY (receipt_id) REFERENCES receipts (id)
            ON DELETE CASCADE,

    CONSTRAINT fk_receipt_lines_category
        FOREIGN KEY (category_id) REFERENCES categories (id),

    CONSTRAINT uk_receipt_lines_receipt_line_number
        UNIQUE (receipt_id, line_number),

    CONSTRAINT chk_receipt_lines_line_type
        CHECK (line_type IN ('ITEM', 'DISCOUNT', 'REFUND', 'CHARGE')),

    CONSTRAINT chk_receipt_lines_line_number
        CHECK (line_number > 0)
);

ALTER SEQUENCE receipt_line_id_seq
    OWNED BY receipt_lines.id;

CREATE INDEX idx_receipt_lines_receipt_category
    ON receipt_lines (receipt_id, category_id);


CREATE SEQUENCE receipt_file_id_seq
    START WITH 1
    INCREMENT BY 50;

CREATE TABLE receipt_files
(
    id                BIGINT PRIMARY KEY            DEFAULT nextval('receipt_file_id_seq'),

    receipt_id        BIGINT               NOT NULL,

    original_filename VARCHAR(255)         NOT NULL,

    storage_key       VARCHAR(1024) UNIQUE NOT NULL,

    content_type      VARCHAR(100)         NOT NULL,

    file_size_bytes   BIGINT               NOT NULL,

    file_hash         VARCHAR(64)          NOT NULL,

    created_at        TIMESTAMPTZ          NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at        TIMESTAMPTZ          NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_receipt_files_receipt
        FOREIGN KEY (receipt_id) REFERENCES receipts (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_receipt_files_size
        CHECK (file_size_bytes > 0)
);

ALTER SEQUENCE receipt_file_id_seq
    OWNED BY receipt_files.id;

CREATE INDEX idx_receipt_files_receipt_id
    ON receipt_files (receipt_id);

CREATE INDEX idx_receipt_files_hash
    ON receipt_files (file_hash);


