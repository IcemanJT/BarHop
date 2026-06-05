package com.barhop.event.dto;

import com.barhop.event.Event;
import com.barhop.event.EventCategory;
import com.barhop.event.EventStatus;

import java.time.LocalDateTime;

/**
 * API response for a single event.
 *
 * The static {@link #from(Event)} factory keeps mapping logic close to the DTO
 * and ensures the bar association is always accessed while the JPA session is open.
 */
public record EventResponse(
        Long id,
        Long barId,
        String barName,
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime,
        EventCategory category,
        Integer maxParticipants,
        EventStatus status,
        LocalDateTime createdAt
) {
    public static EventResponse from(Event event) {
        return new EventResponse(
                event.getId(),
                event.getBar().getId(),
                event.getBar().getName(),
                event.getTitle(),
                event.getDescription(),
                event.getStartTime(),
                event.getEndTime(),
                event.getCategory(),
                event.getMaxParticipants(),
                event.getStatus(),
                event.getCreatedAt()
        );
    }
}
