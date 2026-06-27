package com.barhop.backend.event.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Request body for creating an event.
 * Suggested {@code category} values: QUIZ_NIGHT, KARAOKE, BOARD_GAMES,
 * SPORTS_SCREENING, LIVE_MUSIC, HAPPY_HOUR, OTHER (free-form, not enforced).
 *
 * <p>Time validation (startTime in future, endTime after startTime) is enforced
 * in {@link com.barhop.backend.event.EventService#create} to allow clean unit tests
 * and keep the rule in one place.
 */
@Schema(description = "Request body for creating a new event")
public record CreateEventRequest(

        @Schema(description = "Event title", example = "Quiz Night")
        @NotBlank @Size(max = 150)
        String title,

        @Schema(description = "Optional description", example = "A night of tricky questions!")
        String description,

        @Schema(description = "Start date and time (ISO-8601, must be in the future)", example = "2026-07-10T19:00:00")
        @NotNull
        LocalDateTime startTime,

        @Schema(description = "End date and time (must be after startTime)", example = "2026-07-10T22:00:00")
        @NotNull
        LocalDateTime endTime,

        @Schema(description = "Category: QUIZ_NIGHT, KARAOKE, BOARD_GAMES, SPORTS_SCREENING, LIVE_MUSIC, HAPPY_HOUR, OTHER", example = "QUIZ_NIGHT")
        @Size(max = 50)
        String category,

        @Schema(description = "Maximum number of participants", example = "30")
        @NotNull @Min(1)
        Integer maxParticipants
) {
}