package com.barhop.backend.bar.dto;

import com.barhop.backend.bar.Bar;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record BarResponse(
        Long id,
        String name,
        String description,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalTime opensAt,
        LocalTime closesAt,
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
            bar.getOpensAt(),
            bar.getClosesAt(),
                bar.getOwnerId(),
                bar.getCreatedAt()
        );
    }
}
