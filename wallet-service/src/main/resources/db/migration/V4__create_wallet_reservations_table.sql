CREATE TABLE wallet_reservations (
    id UUID PRIMARY KEY, -- operation_id
    wallet_id UUID NOT NULL REFERENCES wallets(id),
    amount NUMERIC(18, 2) NOT NULL,
    currency_code VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL, -- ACTIVE, COMMITTED, RELEASED, EXPIRED
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    modified_at TIMESTAMP,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_wallet_reservations_wallet_id
    ON wallet_reservations(wallet_id);

CREATE INDEX idx_wallet_reservations_active_expires
    ON wallet_reservations(expires_at) WHERE status = 'ACTIVE';