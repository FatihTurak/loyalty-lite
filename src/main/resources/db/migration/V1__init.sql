-- V1__init.sql : İlk şema oluşturma

CREATE TABLE merchants (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE customers (
    id         BIGSERIAL    PRIMARY KEY,
    full_name  VARCHAR(160) NOT NULL,
    phone      VARCHAR(32)  UNIQUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE transactions (
    id          BIGSERIAL      PRIMARY KEY,
    merchant_id BIGINT         NOT NULL REFERENCES merchants(id),
    customer_id BIGINT         NOT NULL REFERENCES customers(id),
    amount      NUMERIC(12, 2) NOT NULL,
    type        VARCHAR(16)    NOT NULL CHECK (type IN ('PURCHASE', 'REDEEM')),
    points_delta INT           NOT NULL,
    created_at  TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_customer_merchant
    ON transactions (customer_id, merchant_id);
