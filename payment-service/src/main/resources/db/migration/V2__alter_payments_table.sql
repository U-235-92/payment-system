ALTER TABLE payments DROP COLUMN external_id;

ALTER TABLE payments ADD COLUMN external_id UUID;