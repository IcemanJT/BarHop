package com.barhop.backend.bar;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.user.UserRole;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class BarAuthorization {

    private BarAuthorization() {
    }

    public static void assertAuthenticated(AuthPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
    }

    public static void assertCanManageBar(AuthPrincipal principal, Bar bar) {
        assertAuthenticated(principal);
        if (principal.role() == UserRole.ADMIN) {
            return;
        }
        if (bar.getOwnerId() != null && bar.getOwnerId().equals(principal.id())) {
            return;
        }
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
            "Only the bar owner or admin may manage this bar"
        );
    }

    public static void assertCanCreateBar(AuthPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        if (principal.role() == UserRole.ADMIN || principal.role() == UserRole.BAR_OWNER) {
            return;
        }
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only bar owners and admins may create bars"
        );
    }
}
