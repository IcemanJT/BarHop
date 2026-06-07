package com.barhop.backend.event.dto;

import com.barhop.backend.event.Event;
import com.barhop.backend.event.EventStatus;

import java.time.LocalDateTime;

public record EventResponse(
        Long id,
        Long barId,
        String barName,
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String category,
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
