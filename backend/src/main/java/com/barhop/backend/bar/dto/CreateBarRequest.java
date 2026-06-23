package com.barhop.backend.bar.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Request body for creating a bar. Ownership is assigned from the authenticated user.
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

        LocalTime opensAt,

        LocalTime closesAt
) {
}
