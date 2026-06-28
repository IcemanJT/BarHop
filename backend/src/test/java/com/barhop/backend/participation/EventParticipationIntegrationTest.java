package com.barhop.backend.participation;

import com.barhop.backend.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class EventParticipationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private EventParticipationService service;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void joinEvent_fillsCapacityThenMovesUsersToWaitlist() {
        // given
        long eventId = insertEvent(2, "ACTIVE");
        long alice = insertUser();
        long bob = insertUser();
        long carol = insertUser();

        // when
        ParticipationDto first = service.joinEvent(eventId, alice);
        ParticipationDto second = service.joinEvent(eventId, bob);
        ParticipationDto third = service.joinEvent(eventId, carol);

        // then
        assertThat(first.status()).isEqualTo(ParticipationStatus.JOINED);
        assertThat(second.status()).isEqualTo(ParticipationStatus.JOINED);
        assertThat(third.status()).isEqualTo(ParticipationStatus.WAITLIST);
    }

    @Test
    void getCapacity_reflectsJoinedAndWaitlistedCounts() {
        // given
        long eventId = insertEvent(2, "ACTIVE");
        service.joinEvent(eventId, insertUser());
        service.joinEvent(eventId, insertUser());
        service.joinEvent(eventId, insertUser());

        // when
        CapacityDto capacity = service.getCapacity(eventId);

        // then
        assertThat(capacity.joinedCount()).isEqualTo(2L);
        assertThat(capacity.waitlistCount()).isEqualTo(1L);
        assertThat(capacity.availableSpots()).isEqualTo(0L);
        assertThat(capacity.full()).isTrue();
    }

    @Test
    void leaveEvent_marksParticipantAsLeftAndFreesSpotInCapacity() {
        // given
        long eventId = insertEvent(2, "ACTIVE");
        long alice = insertUser();
        service.joinEvent(eventId, alice);
        assertThat(service.getCapacity(eventId).availableSpots()).isEqualTo(1L);

        // when
        ParticipationDto left = service.leaveEvent(eventId, alice);

        // then
        assertThat(left.status()).isEqualTo(ParticipationStatus.LEFT);
        CapacityDto capacity = service.getCapacity(eventId);
        assertThat(capacity.joinedCount()).isEqualTo(0L);
        assertThat(capacity.availableSpots()).isEqualTo(2L);
    }

    @Test
    void getParticipants_excludesUsersWhoLeft() {
        // given
        long eventId = insertEvent(5, "ACTIVE");
        long stays = insertUser();
        long leaves = insertUser();
        service.joinEvent(eventId, stays);
        service.joinEvent(eventId, leaves);
        service.leaveEvent(eventId, leaves);

        // when
        List<ParticipationDto> participants = service.getParticipants(eventId);

        // then
        assertThat(participants).hasSize(1);
        assertThat(participants.get(0).userId()).isEqualTo(stays);
    }

    @Test
    void joinEvent_throwsConflict_whenSameUserJoinsTwice() {
        // given
        long eventId = insertEvent(5, "ACTIVE");
        long alice = insertUser();
        service.joinEvent(eventId, alice);

        // when / then
        assertThatThrownBy(() -> service.joinEvent(eventId, alice))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("already participates");
    }

    @Test
    void joinEvent_throwsBadRequest_forCancelledEvent() {
        // given
        long eventId = insertEvent(5, "CANCELLED");
        long alice = insertUser();

        // when / then
        assertThatThrownBy(() -> service.joinEvent(eventId, alice))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("cancelled or finished");
    }

    private long insertUser() {
        String email = "it-user-" + UUID.randomUUID() + "@example.com";
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO users (email, password_hash, display_name, role)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                email, "test-hash", "Integration User", "USER"
        );
    }

    private long insertEvent(int maxParticipants, String status) {
        long ownerId = insertUser();
        long barId = jdbcTemplate.queryForObject(
                """
                INSERT INTO bars (name, address, owner_id)
                VALUES (?, ?, ?)
                RETURNING id
                """,
                Long.class,
                "Integration Bar", "Test Street 1", ownerId
        );

        LocalDateTime start = LocalDateTime.now().plusDays(7);
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO events (bar_id, title, start_time, end_time, max_participants, status)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                barId, "Integration Event",
                Timestamp.valueOf(start), Timestamp.valueOf(start.plusHours(2)),
                maxParticipants, status
        );
    }
}
