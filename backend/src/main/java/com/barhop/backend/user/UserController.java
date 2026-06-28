package com.barhop.backend.user;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.participation.ParticipationStatus;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;

    public UserController(UserRepository userRepository, JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/me")
    public UserDto getMe(@AuthenticationPrincipal AuthPrincipal principal) {
        return UserDto.from(getCurrentUser(principal));
    }

    @PutMapping("/me")
    public UserDto updateMe(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        User user = getCurrentUser(principal);
        user.setDisplayName(request.displayName().trim());
        return UserDto.from(userRepository.save(user));
    }

    @PutMapping("/me/role")
    public UserDto updateMyRole(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody UpdateProfileRoleRequest request
    ) {
        User user = getCurrentUser(principal);
        if (user.getRole() == UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin role cannot be changed here");
        }
        if (request.role() != UserRole.USER && request.role() != UserRole.BAR_OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only USER or BAR_OWNER roles are allowed");
        }
        user.setRole(request.role());
        return UserDto.from(userRepository.save(user));
    }

    @GetMapping("/me/events")
    public List<UserEventDto> getMyEvents(@AuthenticationPrincipal AuthPrincipal principal) {
        return jdbcTemplate.query(
                """
                SELECT
                    e.id AS event_id,
                    e.title,
                    e.description,
                    e.start_time,
                    e.end_time,
                    e.category,
                    e.status AS event_status,
                    b.id AS bar_id,
                    b.name AS bar_name,
                    ep.status AS participation_status,
                    ep.joined_at
                FROM event_participants ep
                JOIN events e ON e.id = ep.event_id
                JOIN bars b ON b.id = e.bar_id
                WHERE ep.user_id = ?
                  AND ep.status <> 'LEFT'
                ORDER BY e.start_time ASC
                """,
                (rs, rowNum) -> new UserEventDto(
                        rs.getLong("event_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getTimestamp("start_time").toInstant(),
                        rs.getTimestamp("end_time").toInstant(),
                        rs.getString("category"),
                        rs.getString("event_status"),
                        rs.getLong("bar_id"),
                        rs.getString("bar_name"),
                        ParticipationStatus.valueOf(rs.getString("participation_status")),
                        toInstant(rs.getTimestamp("joined_at"))
                ),
                principal.id()
        );
    }

    private User getCurrentUser(AuthPrincipal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return userRepository.findById(principal.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private java.time.Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
