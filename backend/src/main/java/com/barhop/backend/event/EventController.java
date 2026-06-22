package com.barhop.backend.event;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.event.dto.CreateEventRequest;
import com.barhop.backend.event.dto.EventResponse;
import com.barhop.backend.event.dto.UpdateEventRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Events", description = "Manage events within bars")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @Operation(summary = "List active events", description = "Returns all events with status ACTIVE")
    @GetMapping("/events")
    public List<EventResponse> getAll() {
        return eventService.findAllActive();
    }

    @Operation(
            summary = "Search events",
            description = "Filter by category, date, bar and/or status. " +
                    "Defaults to ACTIVE events only. " +
                    "Pass status=CANCELLED or status=FINISHED to browse historical events."
    )
    @GetMapping("/events/search")
    public List<EventResponse> search(
            @Parameter(description = "Category, e.g. QUIZ_NIGHT, KARAOKE, LIVE_MUSIC")
            @RequestParam(required = false) String category,
            @Parameter(description = "Date in YYYY-MM-DD format")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Bar ID")
            @RequestParam(required = false) Long barId,
            @Parameter(description = "Event status: ACTIVE (default), CANCELLED, FINISHED")
            @RequestParam(required = false, defaultValue = "ACTIVE") EventStatus status) {
        return eventService.search(category, date, barId, status);
    }

    @Operation(summary = "Get event details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event found"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @GetMapping("/events/{id}")
    public EventResponse getById(@PathVariable Long id) {
        return eventService.findById(id);
    }

    @Operation(summary = "List events in a bar")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Bar not found")
    })
    @GetMapping("/bars/{barId}/events")
    public List<EventResponse> getByBar(@PathVariable Long barId) {
        return eventService.findByBarId(barId);
    }

    @Operation(
            summary = "Create an event in a bar",
            description = "Only the bar owner or admin may create events (secured via JWT once auth module is in place)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Event created"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "404", description = "Bar not found")
    })
    @PostMapping("/bars/{barId}/events")
    public ResponseEntity<EventResponse> create(
            @PathVariable Long barId,
            @Valid @RequestBody CreateEventRequest request,
            @AuthenticationPrincipal AuthPrincipal principal) {
        EventResponse created = eventService.create(barId, request, principal);
        return ResponseEntity.created(URI.create("/api/events/" + created.id())).body(created);
    }

    @Operation(summary = "Update an event")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Event updated"),
            @ApiResponse(responseCode = "400", description = "Invalid data or endTime before startTime"),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "409", description = "Event is not active")
    })
    @PutMapping("/events/{id}")
    public EventResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEventRequest request,
            @AuthenticationPrincipal AuthPrincipal principal) {
        return eventService.update(id, request, principal);
    }

    @Operation(
            summary = "Cancel an event",
            description = "Soft-delete: sets status to CANCELLED. Finished events cannot be cancelled."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Event cancelled"),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "409", description = "Event is already finished")
    })
    @DeleteMapping("/events/{id}")
    public ResponseEntity<Void> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthPrincipal principal) {
        eventService.cancel(id, principal);
        return ResponseEntity.noContent().build();
    }
}