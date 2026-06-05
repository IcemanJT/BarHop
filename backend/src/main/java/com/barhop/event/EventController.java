package com.barhop.event;

import com.barhop.event.dto.CreateEventRequest;
import com.barhop.event.dto.EventResponse;
import com.barhop.event.dto.UpdateEventRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for the events resource.
 *
 * Endpoint summary:
 * <pre>
 *   GET    /api/events                         → list all active events
 *   GET    /api/events/search?category=&date=&barId=  → filtered search
 *   GET    /api/events/{id}                    → single event
 *   GET    /api/bars/{barId}/events            → events for a specific bar
 *   POST   /api/bars/{barId}/events            → create event (auth required)
 *   PUT    /api/events/{id}                    → update event (auth required)
 *   DELETE /api/events/{id}                    → cancel event (auth required)
 * </pre>
 *
 * Note: /events/search must be declared before /events/{id} so Spring MVC
 * matches the literal path "search" before the Long path variable.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getAll() {
        return ResponseEntity.ok(eventService.findAllActive());
    }

    /**
     * Search events with optional filters.
     *
     * @param category  e.g. QUIZ_NIGHT, KARAOKE
     * @param date      ISO date string, e.g. 2025-09-20
     * @param barId     bar id
     */
    @GetMapping("/events/search")
    public ResponseEntity<List<EventResponse>> search(
            @RequestParam(required = false) EventCategory category,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long barId) {
        return ResponseEntity.ok(eventService.search(category, date, barId));
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.findById(id));
    }

    @GetMapping("/bars/{barId}/events")
    public ResponseEntity<List<EventResponse>> getByBar(@PathVariable Long barId) {
        return ResponseEntity.ok(eventService.findByBarId(barId));
    }

    @PostMapping("/bars/{barId}/events")
    public ResponseEntity<EventResponse> create(
            @PathVariable Long barId,
            @Valid @RequestBody CreateEventRequest request) {
        EventResponse created = eventService.create(barId, request);
        URI location = URI.create("/api/events/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/events/{id}")
    public ResponseEntity<EventResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEventRequest request) {
        return ResponseEntity.ok(eventService.update(id, request));
    }

    /** Soft-deletes an event (sets status to CANCELLED). Returns 204. */
    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        eventService.cancel(id);
        return ResponseEntity.noContent().build();
    }
}
