-- Topic 26: the schema Testcontainers loads into the PostgreSQL container before the tests.
CREATE TABLE payments (
    reference  VARCHAR(36)    PRIMARY KEY,
    merchant   VARCHAR(100)   NOT NULL,
    amount     NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    status     VARCHAR(20)    NOT NULL CHECK (status IN ('AUTHORISED', 'CAPTURED', 'REFUNDED')),
    created_at TIMESTAMPTZ    NOT NULL DEFAULT now()
);

-- Every refund leaves an audit row. The reason is required.
CREATE TABLE payment_audit (
    id        BIGSERIAL    PRIMARY KEY,
    reference VARCHAR(36)  NOT NULL REFERENCES payments (reference),
    reason    VARCHAR(200) NOT NULL
);
