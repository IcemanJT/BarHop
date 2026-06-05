package com.barhop.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    /**
     * Fetch a single event together with its bar — avoids lazy-load
     * when building EventResponse outside the original load call.
     */
    @Query("SELECT e FROM Event e JOIN FETCH e.bar WHERE e.id = :id")
    Optional<Event> findByIdWithBar(@Param("id") Long id);

    /**
     * All events for a given bar, bar pre-fetched, sorted by start time.
     */
    @Query("SELECT e FROM Event e JOIN FETCH e.bar WHERE e.bar.id = :barId ORDER BY e.startTime ASC")
    List<Event> findByBarIdWithBar(@Param("barId") Long barId);

    /**
     * All events matching a given status, bar pre-fetched, sorted by start time.
     */
    @Query("SELECT e FROM Event e JOIN FETCH e.bar WHERE e.status = :status ORDER BY e.startTime ASC")
    List<Event> findByStatusWithBar(@Param("status") EventStatus status);
}
