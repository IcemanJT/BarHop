package com.barhop.backend.event;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.bar.Bar;
import com.barhop.backend.bar.BarAuthorization;
import com.barhop.backend.bar.BarRepository;
import com.barhop.backend.event.dto.CreateEventRequest;
import com.barhop.backend.event.dto.EventResponse;
import com.barhop.backend.event.dto.UpdateEventRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final BarRepository barRepository;

    public EventService(EventRepository eventRepository, BarRepository barRepository) {
        this.eventRepository = eventRepository;
        this.barRepository = barRepository;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAllActive() {
        return eventRepository.findByStatusWithBar(EventStatus.ACTIVE)
                .stream().map(EventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        return EventResponse.from(getEventOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findByBarId(Long barId) {
        if (!barRepository.existsById(barId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: " + barId);
        }
        return eventRepository.findByBarIdWithBar(barId)
                .stream().map(EventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> search(String category, LocalDate date, Long barId, EventStatus status) {
        LocalDateTime dayStart = date != null ? date.atStartOfDay() : null;
        LocalDateTime dayEnd = date != null ? date.plusDays(1).atStartOfDay() : null;
        return eventRepository.search(category, barId, dayStart, dayEnd, status)
                .stream().map(EventResponse::from).toList();
    }

    @Transactional
    public EventResponse create(Long barId, CreateEventRequest req, AuthPrincipal principal) {
        Bar bar = barRepository.findById(barId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: " + barId));
        BarAuthorization.assertCanManageBar(principal, bar);

        validateTimes(req.startTime(), req.endTime());
        validateStartTimeInFuture(req.startTime());

        Event event = new Event();
        event.setBar(bar);
        event.setTitle(req.title());
        event.setDescription(req.description());
        event.setStartTime(req.startTime());
        event.setEndTime(req.endTime());
        event.setCategory(req.category());
        event.setMaxParticipants(req.maxParticipants());
        // status = ACTIVE and createdAt are set by @PrePersist in Event

        return EventResponse.from(eventRepository.save(event));
    }

    @Transactional
    public EventResponse update(Long id, UpdateEventRequest req, AuthPrincipal principal) {
        Event event = getEventOrThrow(id);
        BarAuthorization.assertCanManageBar(principal, event.getBar());
        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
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

    /** Soft-delete: sets status to CANCELLED. Finished events cannot be cancelled. */
    @Transactional
    public void cancel(Long id, AuthPrincipal principal) {
        Event event = getEventOrThrow(id);
        BarAuthorization.assertCanManageBar(principal, event.getBar());
        if (event.getStatus() == EventStatus.FINISHED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot cancel an event that has already finished");
        }
        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    private Event getEventOrThrow(Long id) {
        return eventRepository.findByIdWithBar(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found with id: " + id));
    }

    private void validateTimes(LocalDateTime startTime, LocalDateTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
    }

    private void validateStartTimeInFuture(LocalDateTime startTime) {
        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time must be in the future");
        }
    }
}