package com.barhop.backend.participation;

public record CapacityDto(
        Long eventId,
        Integer maxParticipants,
        long joinedCount,
        long waitlistCount,
        long availableSpots,
        boolean full
) {
}