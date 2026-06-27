package com.barhop.backend.user;

import com.barhop.backend.participation.ParticipationStatus;

import java.time.Instant;

public record UserEventDto(
        Long eventId,
        String title,
        String description,
        Instant startTime,
        Instant endTime,
        String category,
        String eventStatus,
        Long barId,
        String barName,
        ParticipationStatus participationStatus,
        Instant joinedAt
) {
}
