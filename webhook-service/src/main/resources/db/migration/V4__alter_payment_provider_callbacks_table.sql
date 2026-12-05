CREATE INDEX payment_provider_callbacks_transaction_id_idx
    ON payment_provider_callbacks (transaction_id);

CREATE INDEX payment_provider_callbacks_payment_id_idx
    ON payment_provider_callbacks (payment_id);