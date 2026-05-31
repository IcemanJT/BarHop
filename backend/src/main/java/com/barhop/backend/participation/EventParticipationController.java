package com.barhop.backend.participation;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EventParticipationController {

    private final EventParticipationService service;

    public EventParticipationController(EventParticipationService service) {
        this.service = service;
    }

    @PostMapping("/events/{eventId}/join")
    public ParticipationDto joinEvent(
            @PathVariable Long eventId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return service.joinEvent(eventId, userId);
    }

    @DeleteMapping("/events/{eventId}/leave")
    public ParticipationDto leaveEvent(
            @PathVariable Long eventId,
            @RequestHeader("X-User-Id") Long userId
    ) {
        return service.leaveEvent(eventId, userId);
    }

    @GetMapping("/events/{eventId}/participants")
    public List<ParticipationDto> getParticipants(@PathVariable Long eventId) {
        return service.getParticipants(eventId);
    }

    @GetMapping("/users/me/participations")
    public List<ParticipationDto> getMyParticipations(
            @RequestHeader("X-User-Id") Long userId
    ) {
        return service.getMyParticipations(userId);
    }

    @GetMapping("/events/{eventId}/capacity")
    public CapacityDto getCapacity(@PathVariable Long eventId) {
        return service.getCapacity(eventId);
    }
}