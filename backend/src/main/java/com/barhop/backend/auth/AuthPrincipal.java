package com.barhop.backend.auth;

import com.barhop.backend.user.User;
import com.barhop.backend.user.UserRole;

public record AuthPrincipal(
        Long id,
        String email,
        String displayName,
        UserRole role
) {
    public static AuthPrincipal from(User user) {
        return new AuthPrincipal(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole()
        );
    }
}
