package com.barhop.event;

import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Static factory methods for building JPA {@link Specification}s used
 * by the {@code GET /api/events/search} endpoint.
 *
 * Each method returns {@code null} when the parameter is absent — Spring Data
 * treats a null Specification as "no restriction", so callers can safely
 * compose these with {@link Specification#where} and {@link Specification#and}.
 */
public final class EventSpecifications {

    private EventSpecifications() {}

    /** Restrict by category (exact match). */
    public static Specification<Event> hasCategory(EventCategory category) {
        return (root, query, cb) ->
                category == null ? null : cb.equal(root.get("category"), category);
    }

    /** Restrict by owning bar id. */
    public static Specification<Event> hasBarId(Long barId) {
        return (root, query, cb) ->
                barId == null ? null : cb.equal(root.get("bar").get("id"), barId);
    }

    /**
     * Restrict to events whose {@code startTime} falls on the given calendar date
     * (i.e. between {@code date 00:00} inclusive and {@code date+1 00:00} exclusive).
     */
    public static Specification<Event> startsOnDate(LocalDate date) {
        if (date == null) return (root, query, cb) -> null;
        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to   = date.plusDays(1).atStartOfDay();
        return (root, query, cb) -> cb.and(
                cb.greaterThanOrEqualTo(root.get("startTime"), from),
                cb.lessThan(root.get("startTime"), to)
        );
    }

    /**
     * Eagerly fetches the bar association to prevent N+1 queries.
     * Must be excluded from Hibernate count queries (which check the long result type).
     */
    public static Specification<Event> withBarFetched() {
        return (root, query, cb) -> {
            if (!Long.class.equals(query.getResultType()) && !long.class.equals(query.getResultType())) {
                root.fetch("bar", JoinType.LEFT);
                query.distinct(true); // prevent duplicate rows from join
            }
            return null; // no WHERE restriction — fetch only
        };
    }
}
