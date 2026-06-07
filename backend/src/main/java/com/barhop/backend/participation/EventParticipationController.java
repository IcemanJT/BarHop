package com.barhop.backend.participation;

import com.barhop.backend.auth.AuthPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return service.joinEvent(eventId, principal.id());
    }

    @DeleteMapping("/events/{eventId}/leave")
    public ParticipationDto leaveEvent(
            @PathVariable Long eventId,
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return service.leaveEvent(eventId, principal.id());
    }

    @GetMapping("/events/{eventId}/participants")
    public List<ParticipationDto> getParticipants(@PathVariable Long eventId) {
        return service.getParticipants(eventId);
    }

    @GetMapping("/users/me/participations")
    public List<ParticipationDto> getMyParticipations(
            @AuthenticationPrincipal AuthPrincipal principal
    ) {
        return service.getMyParticipations(principal.id());
    }

    @GetMapping("/events/{eventId}/capacity")
    public CapacityDto getCapacity(@PathVariable Long eventId) {
        return service.getCapacity(eventId);
    }
}