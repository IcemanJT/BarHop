package com.barhop.backend.bar.dto;

import com.barhop.backend.bar.Bar;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BarResponse(
        Long id,
        String name,
        String description,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String openingHours,
        Long ownerId,
        LocalDateTime createdAt
) {
    public static BarResponse from(Bar bar) {
        return new BarResponse(
                bar.getId(),
                bar.getName(),
                bar.getDescription(),
                bar.getAddress(),
                bar.getLatitude(),
                bar.getLongitude(),
                bar.getOpeningHours(),
                bar.getOwnerId(),
                bar.getCreatedAt()
        );
    }
}
