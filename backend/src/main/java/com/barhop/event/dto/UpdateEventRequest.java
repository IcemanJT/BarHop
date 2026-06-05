package com.barhop.event.dto;

import com.barhop.event.EventCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Request body for {@code PUT /api/events/{id}}.
 *
 * Note: {@code @Future} is intentionally omitted for {@code startTime} —
 * an existing event's time may already be in the past when editing minor details.
 * Business-level time consistency is enforced in {@code EventService}.
 */
public record UpdateEventRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        String description,

        @NotNull(message = "Start time is required")
        LocalDateTime startTime,

        @NotNull(message = "End time is required")
        LocalDateTime endTime,

        @NotNull(message = "Category is required")
        EventCategory category,

        @Min(value = 1, message = "Max participants must be at least 1")
        Integer maxParticipants

) {}
