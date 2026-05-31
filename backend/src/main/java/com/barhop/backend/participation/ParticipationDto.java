package com.barhop.backend.participation;

import java.time.Instant;

public record ParticipationDto(
        Long id,
        Long eventId,
        Long userId,
        ParticipationStatus status,
        Instant joinedAt
) {
    public static ParticipationDto from(EventParticipant participant) {
        return new ParticipationDto(
                participant.getId(),
                participant.getEventId(),
                participant.getUserId(),
                participant.getStatus(),
                participant.getJoinedAt()
        );
    }
}