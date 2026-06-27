package com.barhop.backend.user;

import java.time.Instant;

public record UserDto(
        Long id,
        String email,
        String displayName,
        UserRole role,
        AuthProvider authProvider,
        Instant createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                user.getAuthProvider(),
                user.getCreatedAt()
        );
    }
}
