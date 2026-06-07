ALTER TABLE users
    ALTER COLUMN password_hash DROP NOT NULL,
    ADD COLUMN auth_provider VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
    ADD COLUMN google_sub VARCHAR(255);

ALTER TABLE users
    ADD CONSTRAINT uq_users_google_sub UNIQUE (google_sub);

UPDATE users
SET password_hash = '{noop}password',
    auth_provider = 'LOCAL'
WHERE password_hash = 'demo-password-hash';
