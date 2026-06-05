package com.barhop.event;

/**
 * Lifecycle status of an event.
 * Must stay in sync with the CHECK constraint in V3__create_events.sql.
 */
public enum EventStatus {
    ACTIVE,
    CANCELLED,
    FINISHED
}
