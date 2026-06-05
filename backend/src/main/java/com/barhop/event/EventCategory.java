package com.barhop.event;

/**
 * Supported event categories.
 * Must stay in sync with the CHECK constraint in V3__create_events.sql.
 */
public enum EventCategory {
    QUIZ_NIGHT,
    KARAOKE,
    BOARD_GAMES,
    SPORTS_SCREENING,
    LIVE_MUSIC,
    HAPPY_HOUR,
    OTHER
}
