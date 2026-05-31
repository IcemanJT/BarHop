package com.barhop.backend.participation;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class EventParticipationService {

    private final EventParticipantRepository repository;
    private final JdbcTemplate jdbcTemplate;

    public EventParticipationService(EventParticipantRepository repository, JdbcTemplate jdbcTemplate) {
        this.repository = repository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public ParticipationDto joinEvent(Long eventId, Long userId) {
        EventInfo event = getEventInfo(eventId);

        if ("CANCELLED".equals(event.status()) || "FINISHED".equals(event.status())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot join cancelled or finished event"
            );
        }

        var existing = repository.findByEventIdAndUserId(eventId, userId);

        if (existing.isPresent()) {
            EventParticipant participant = existing.get();

            if (participant.getStatus() == ParticipationStatus.JOINED ||
                    participant.getStatus() == ParticipationStatus.WAITLIST) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "User already participates in this event"
                );
            }

            ParticipationStatus newStatus = determineStatus(event);
            participant.setStatus(newStatus);
            participant.setJoinedAt(Instant.now());

            return ParticipationDto.from(repository.save(participant));
        }

        ParticipationStatus status = determineStatus(event);
        EventParticipant participant = new EventParticipant(eventId, userId, status);

        return ParticipationDto.from(repository.save(participant));
    }

    public ParticipationDto leaveEvent(Long eventId, Long userId) {
        EventParticipant participant = repository.findByEventIdAndUserId(eventId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Participation not found"
                ));

        participant.setStatus(ParticipationStatus.LEFT);

        return ParticipationDto.from(repository.save(participant));
    }

    public List<ParticipationDto> getParticipants(Long eventId) {
        return repository
                .findByEventIdAndStatusNotOrderByJoinedAtAsc(eventId, ParticipationStatus.LEFT)
                .stream()
                .map(ParticipationDto::from)
                .toList();
    }

    public List<ParticipationDto> getMyParticipations(Long userId) {
        return repository
                .findByUserIdAndStatusNotOrderByJoinedAtDesc(userId, ParticipationStatus.LEFT)
                .stream()
                .map(ParticipationDto::from)
                .toList();
    }

    public CapacityDto getCapacity(Long eventId) {
        EventInfo event = getEventInfo(eventId);

        long joinedCount = repository.countByEventIdAndStatus(eventId, ParticipationStatus.JOINED);
        long waitlistCount = repository.countByEventIdAndStatus(eventId, ParticipationStatus.WAITLIST);
        long availableSpots = Math.max(event.maxParticipants() - joinedCount, 0);
        boolean full = joinedCount >= event.maxParticipants();

        return new CapacityDto(
                eventId,
                event.maxParticipants(),
                joinedCount,
                waitlistCount,
                availableSpots,
                full
        );
    }

    private ParticipationStatus determineStatus(EventInfo event) {
        long joinedCount = repository.countByEventIdAndStatus(event.id(), ParticipationStatus.JOINED);

        if (joinedCount >= event.maxParticipants()) {
            return ParticipationStatus.WAITLIST;
        }

        return ParticipationStatus.JOINED;
    }

    private EventInfo getEventInfo(Long eventId) {
        List<EventInfo> events = jdbcTemplate.query(
                """
                SELECT id, status, max_participants
                FROM events
                WHERE id = ?
                """,
                (rs, rowNum) -> new EventInfo(
                        rs.getLong("id"),
                        rs.getString("status"),
                        rs.getInt("max_participants")
                ),
                eventId
        );

        if (events.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found");
        }

        return events.get(0);
    }

    private record EventInfo(
            Long id,
            String status,
            Integer maxParticipants
    ) {
    }
}