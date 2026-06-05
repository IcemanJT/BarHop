-- ================================================================
-- V2: Stub tables required by the events module (Person 3)
--
-- IMPORTANT FOR TEAMMATES:
--   Person 1 (auth/users module): add your columns to app_users
--     via a later migration (e.g. V5__users_full.sql):
--     ALTER TABLE app_users ADD COLUMN password_hash TEXT NOT NULL DEFAULT '';
--     ALTER TABLE app_users ADD COLUMN display_name VARCHAR(100);
--
--   Person 2 (bars module): add your columns to bars
--     via a later migration (e.g. V6__bars_full.sql):
--     ALTER TABLE bars ADD COLUMN description TEXT;
--     ALTER TABLE bars ADD COLUMN address VARCHAR(500);
--     ... etc.
--
-- These stubs are the minimal schema needed for FK constraints.
-- ================================================================

-- ── Users ─────────────────────────────────────────────────────────
CREATE TABLE app_users (
    id          BIGSERIAL    PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER'
                             CHECK (role IN ('USER', 'BAR_OWNER', 'ADMIN')),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ── Bars ──────────────────────────────────────────────────────────
CREATE TABLE bars (
    id          BIGSERIAL    PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    owner_id    BIGINT       REFERENCES app_users(id) ON DELETE SET NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bars_owner_id ON bars(owner_id);
