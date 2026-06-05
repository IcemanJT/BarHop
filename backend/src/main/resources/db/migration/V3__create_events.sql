-- ================================================================
-- V3: Events table (Person 3)
-- ================================================================

CREATE TABLE events (
    id               BIGSERIAL    PRIMARY KEY,
    bar_id           BIGINT       NOT NULL
                                  REFERENCES bars(id) ON DELETE RESTRICT,
    title            VARCHAR(200) NOT NULL,
    description      TEXT,
    start_time       TIMESTAMP    NOT NULL,
    end_time         TIMESTAMP    NOT NULL,
    category         VARCHAR(50)  NOT NULL
                                  CHECK (category IN (
                                      'QUIZ_NIGHT', 'KARAOKE', 'BOARD_GAMES',
                                      'SPORTS_SCREENING', 'LIVE_MUSIC', 'HAPPY_HOUR', 'OTHER'
                                  )),
    max_participants INTEGER,
    status           VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE'
                                  CHECK (status IN ('ACTIVE', 'CANCELLED', 'FINISHED')),
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT events_end_after_start  CHECK (end_time > start_time),
    CONSTRAINT events_max_positive     CHECK (max_participants IS NULL OR max_participants > 0)
);

-- Indexes for common query patterns
CREATE INDEX idx_events_bar_id     ON events(bar_id);
CREATE INDEX idx_events_category   ON events(category);
CREATE INDEX idx_events_start_time ON events(start_time);
CREATE INDEX idx_events_status     ON events(status);
-- Composite index for the most common filter: active events sorted by time
CREATE INDEX idx_events_status_start ON events(status, start_time);
