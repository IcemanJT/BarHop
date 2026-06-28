package com.barhop.backend.event;

import com.barhop.backend.AbstractIntegrationTest;
import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.event.dto.CreateEventRequest;
import com.barhop.backend.event.dto.EventResponse;
import com.barhop.backend.user.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class EventIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private EventService eventService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final LocalDateTime futureStart = LocalDateTime.now().plusDays(7);
    private final LocalDateTime futureEnd = LocalDateTime.now().plusDays(7).plusHours(2);

    @Test
    void create_persistsEventLinkedToBarWithActiveStatus() {
        // given
        AuthPrincipal owner = insertOwner();
        long barId = insertBar(owner.id());
        CreateEventRequest request = new CreateEventRequest(
                "Quiz Night", "Opis", futureStart, futureEnd, "QUIZ_NIGHT", 30);

        // when
        EventResponse created = eventService.create(barId, request, owner);

        // then
        EventResponse reloaded = eventService.findById(created.id());
        assertThat(reloaded.title()).isEqualTo("Quiz Night");
        assertThat(reloaded.barId()).isEqualTo(barId);
        assertThat(reloaded.barName()).isEqualTo("Integration Bar");
        assertThat(reloaded.maxParticipants()).isEqualTo(30);
        assertThat(reloaded.status()).isEqualTo(EventStatus.ACTIVE);
        assertThat(reloaded.createdAt()).isNotNull();
    }

    @Test
    void create_throws404_whenBarDoesNotExist() {
        // given
        AuthPrincipal owner = insertOwner();
        CreateEventRequest request = new CreateEventRequest(
                "Quiz Night", null, futureStart, futureEnd, "QUIZ_NIGHT", 30);

        // when / then
        assertThatThrownBy(() -> eventService.create(99999L, request, owner))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99999");
    }

    @Test
    void create_throws400_whenEndTimeBeforeStartTime() {
        // given
        AuthPrincipal owner = insertOwner();
        long barId = insertBar(owner.id());
        CreateEventRequest request = new CreateEventRequest(
                "Quiz Night", null, futureStart, futureStart.minusHours(1), "QUIZ_NIGHT", 30);

        // when / then
        assertThatThrownBy(() -> eventService.create(barId, request, owner))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("End time must be after start time");
    }

    @Test
    void create_throws400_whenStartTimeInPast() {
        // given
        AuthPrincipal owner = insertOwner();
        long barId = insertBar(owner.id());
        CreateEventRequest request = new CreateEventRequest(
                "Quiz Night", null,
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusHours(1),
                "QUIZ_NIGHT", 30);

        // when / then
        assertThatThrownBy(() -> eventService.create(barId, request, owner))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Start time must be in the future");
    }

    @Test
    void findByBarId_returnsEventsCreatedForThatBar() {
        // given
        AuthPrincipal owner = insertOwner();
        long barId = insertBar(owner.id());
        eventService.create(barId, new CreateEventRequest(
                "Quiz Night", null, futureStart, futureEnd, "QUIZ_NIGHT", 30), owner);
        eventService.create(barId, new CreateEventRequest(
                "Karaoke", null, futureStart, futureEnd, "KARAOKE", 20), owner);

        // when
        List<EventResponse> events = eventService.findByBarId(barId);

        // then
        assertThat(events).extracting(EventResponse::title)
                .containsExactlyInAnyOrder("Quiz Night", "Karaoke");
    }

    @Test
    void cancel_softDeletesEventBySettingStatusToCancelled() {
        // given
        AuthPrincipal owner = insertOwner();
        long barId = insertBar(owner.id());
        EventResponse created = eventService.create(barId, new CreateEventRequest(
                "Quiz Night", null, futureStart, futureEnd, "QUIZ_NIGHT", 30), owner);

        // when
        eventService.cancel(created.id(), owner);

        // then
        EventResponse reloaded = eventService.findById(created.id());
        assertThat(reloaded.status()).isEqualTo(EventStatus.CANCELLED);
    }

    private AuthPrincipal insertOwner() {
        String email = "it-event-" + UUID.randomUUID() + "@example.com";
        Long userId = jdbcTemplate.queryForObject(
                """
                INSERT INTO users (email, password_hash, display_name, role)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                email, "test-hash", "Integration Owner", UserRole.BAR_OWNER.name()
        );
        return new AuthPrincipal(userId, email, "Integration Owner", UserRole.BAR_OWNER);
    }

    private long insertBar(long ownerId) {
        return jdbcTemplate.queryForObject(
                """
                INSERT INTO bars (name, address, owner_id)
                VALUES (?, ?, ?)
                RETURNING id
                """,
                Long.class,
                "Integration Bar", "Test Street 1", ownerId
        );
    }
}
