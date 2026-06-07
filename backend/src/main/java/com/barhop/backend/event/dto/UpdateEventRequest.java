package com.barhop.backend.event.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Request body for updating an event. {@code @Future} is intentionally omitted
 * on {@code startTime}; time consistency is enforced in the service.
 */
public record UpdateEventRequest(

        @NotBlank @Size(max = 150)
        String title,

        String description,

        @NotNull
        LocalDateTime startTime,

        @NotNull
        LocalDateTime endTime,

        @Size(max = 50)
        String category,

        @NotNull @Min(1)
        Integer maxParticipants
) {
}
