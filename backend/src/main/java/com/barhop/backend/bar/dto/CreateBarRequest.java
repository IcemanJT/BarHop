package com.barhop.backend.bar.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Request body for creating a bar. {@code ownerId} is optional for now;
 * once the auth module (Person 1) is in place it will come from the
 * authenticated user instead of the request body.
 */
public record CreateBarRequest(

        @NotBlank @Size(max = 150)
        String name,

        String description,

        @NotBlank @Size(max = 255)
        String address,

        @DecimalMin("-90.0") @DecimalMax("90.0")
        BigDecimal latitude,

        @DecimalMin("-180.0") @DecimalMax("180.0")
        BigDecimal longitude,

        @Size(max = 255)
        String openingHours,

        Long ownerId
) {
}
