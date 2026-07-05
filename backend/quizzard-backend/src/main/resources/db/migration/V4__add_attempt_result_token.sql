ALTER TABLE attempts ADD COLUMN result_token VARCHAR(36);

UPDATE attempts SET result_token = gen_random_uuid()::text WHERE result_token IS NULL;

ALTER TABLE attempts ALTER COLUMN result_token SET NOT NULL;

ALTER TABLE attempts ADD CONSTRAINT uq_attempts_result_token UNIQUE (result_token);
