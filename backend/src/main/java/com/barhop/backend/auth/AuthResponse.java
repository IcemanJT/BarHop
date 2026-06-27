package com.barhop.backend.auth;

import com.barhop.backend.user.UserDto;

public record AuthResponse(
        String token,
        UserDto user
) {
}
