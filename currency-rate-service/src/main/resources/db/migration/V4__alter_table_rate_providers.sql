ALTER TABLE conversion_providers_rates
    ALTER COLUMN provider_code TYPE VARCHAR(30); -- Frankfurter returns provider code length more than 10