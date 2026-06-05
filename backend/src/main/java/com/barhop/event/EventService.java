package com.barhop.event;

import com.barhop.bar.Bar;
import com.barhop.bar.BarRepository;
import com.barhop.common.exception.ConflictException;
import com.barhop.common.exception.NotFoundException;
import com.barhop.event.dto.CreateEventRequest;
import com.barhop.event.dto.EventResponse;
import com.barhop.event.dto.UpdateEventRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final BarRepository   barRepository;

    /** Returns all ACTIVE events sorted by start time. */
    @Transactional(readOnly = true)
    public List<EventResponse> findAllActive() {
        return eventRepository.findByStatusWithBar(EventStatus.ACTIVE)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    /** Returns a single event by id, loading the bar eagerly. */
    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        return eventRepository.findByIdWithBar(id)
                .map(EventResponse::from)
                .orElseThrow(() -> new NotFoundException("Event not found with id: " + id));
    }

    /** Returns all events for the given bar (regardless of status). */
    @Transactional(readOnly = true)
    public List<EventResponse> findByBarId(Long barId) {
        if (!barRepository.existsById(barId)) {
            throw new NotFoundException("Bar not found with id: " + barId);
        }
        return eventRepository.findByBarIdWithBar(barId)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    /**
     * Flexible search — all parameters are optional.
     *
     * @param category  filter by event category
     * @param date      filter by exact calendar day of start time
     * @param barId     filter by bar
     */
    @Transactional(readOnly = true)
    public List<EventResponse> search(EventCategory category, LocalDate date, Long barId) {
        Specification<Event> spec = Specification
                .where(EventSpecifications.withBarFetched())
                .and(EventSpecifications.hasCategory(category))
                .and(EventSpecifications.hasBarId(barId))
                .and(EventSpecifications.startsOnDate(date));

        Sort sort = Sort.by(Sort.Direction.ASC, "startTime");

        return eventRepository.findAll(spec, sort)
                .stream()
                .map(EventResponse::from)
                .toList();
    }

    /**
     * Creates a new ACTIVE event in the given bar.
     *
     * TODO (Person 1 — auth module): before saving, check that the
     * authenticated user is the bar owner or ADMIN:
     * <pre>
     *   Long currentUserId = SecurityUtils.getCurrentUserId();
     *   if (!bar.getOwnerId().equals(currentUserId) && !SecurityUtils.hasRole("ADMIN")) {
     *       throw new ForbiddenException("Only the bar owner or admin can create events");
     *   }
     * </pre>
     */
    @Transactional
    public EventResponse create(Long barId, CreateEventRequest req) {
        Bar bar = barRepository.findById(barId)
                .orElseThrow(() -> new NotFoundException("Bar not found with id: " + barId));

        validateTimes(req.startTime(), req.endTime());

        Event event = Event.builder()
                .bar(bar)
                .title(req.title())
                .description(req.description())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .category(req.category())
                .maxParticipants(req.maxParticipants())
                .status(EventStatus.ACTIVE)
                .build();

        return EventResponse.from(eventRepository.save(event));
    }

    /**
     * Updates all mutable fields of an ACTIVE event.
     *
     * TODO (Person 1): add ownership / admin check (same pattern as create).
     */
    @Transactional
    public EventResponse update(Long id, UpdateEventRequest req) {
        Event event = findEventOrThrow(id);

        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new ConflictException(
                    "Cannot update an event with status " + event.getStatus());
        }

        validateTimes(req.startTime(), req.endTime());

        event.setTitle(req.title());
        event.setDescription(req.description());
        event.setStartTime(req.startTime());
        event.setEndTime(req.endTime());
        event.setCategory(req.category());
        event.setMaxParticipants(req.maxParticipants());

        return EventResponse.from(eventRepository.save(event));
    }

    /**
     * Soft-deletes an event by setting its status to CANCELLED.
     * Finished events cannot be cancelled.
     *
     * TODO (Person 1): add ownership / admin check.
     */
    @Transactional
    public void cancel(Long id) {
        Event event = findEventOrThrow(id);

        if (event.getStatus() == EventStatus.FINISHED) {
            throw new ConflictException("Cannot cancel an event that has already finished");
        }
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ConflictException("Event is already cancelled");
        }

        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    private Event findEventOrThrow(Long id) {
        // Uses JOIN FETCH so the bar is available for EventResponse.from()
        return eventRepository.findByIdWithBar(id)
                .orElseThrow(() -> new NotFoundException("Event not found with id: " + id));
    }

    private void validateTimes(LocalDateTime startTime, LocalDateTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
    }
}
