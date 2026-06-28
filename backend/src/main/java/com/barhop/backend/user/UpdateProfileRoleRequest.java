package com.barhop.backend.user;

import jakarta.validation.constraints.NotNull;

public record UpdateProfileRoleRequest(
        @NotNull UserRole role
) {
}
