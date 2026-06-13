package com.barhop.backend.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    /** Loads an event together with its bar to avoid a lazy-load after the session closes. */
    @Query("SELECT e FROM Event e JOIN FETCH e.bar WHERE e.id = :id")
    Optional<Event> findByIdWithBar(@Param("id") Long id);

    @Query("SELECT e FROM Event e JOIN FETCH e.bar WHERE e.status = :status ORDER BY e.startTime ASC")
    List<Event> findByStatusWithBar(@Param("status") EventStatus status);

    @Query("SELECT e FROM Event e JOIN FETCH e.bar WHERE e.bar.id = :barId ORDER BY e.startTime ASC")
    List<Event> findByBarIdWithBar(@Param("barId") Long barId);

    /**
     * Filtered search. Every filter is optional: a null argument disables that condition.
     * Date filtering is expressed as a [dayStart, dayEnd) range.
     * {@code status} is required; the controller always provides a default of ACTIVE.
     */
    @Query("""
            SELECT e FROM Event e JOIN FETCH e.bar
            WHERE e.status = :status
              AND (cast(:category as String) IS NULL OR e.category = :category)
              AND (cast(:barId as Long) IS NULL OR e.bar.id = :barId)
              AND (cast(:dayStart as LocalDateTime) IS NULL
                   OR (e.startTime >= :dayStart AND e.startTime < :dayEnd))
            ORDER BY e.startTime ASC
            """)
    List<Event> search(@Param("category") String category,
                       @Param("barId") Long barId,
                       @Param("dayStart") LocalDateTime dayStart,
                       @Param("dayEnd") LocalDateTime dayEnd,
                       @Param("status") EventStatus status);
}