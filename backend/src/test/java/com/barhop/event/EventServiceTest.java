package com.barhop.event;

import com.barhop.bar.Bar;
import com.barhop.bar.BarRepository;
import com.barhop.common.exception.ConflictException;
import com.barhop.common.exception.NotFoundException;
import com.barhop.event.dto.CreateEventRequest;
import com.barhop.event.dto.EventResponse;
import com.barhop.event.dto.UpdateEventRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link EventService}.
 *
 * Pure Mockito — no Spring context, no database required.
 * Run with: ./mvnw test -pl backend
 */
@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock private EventRepository eventRepository;
    @Mock private BarRepository   barRepository;

    @InjectMocks
    private EventService eventService;

    // ── Fixtures ─────────────────────────────────────────────────────

    private static final LocalDateTime FUTURE         = LocalDateTime.now().plusDays(1);
    private static final LocalDateTime FURTHER_FUTURE = LocalDateTime.now().plusDays(2);

    private Bar   bar;
    private Event activeEvent;
    private Event cancelledEvent;
    private Event finishedEvent;

    @BeforeEach
    void setUp() {
        bar = new Bar();
        bar.setId(1L);
        bar.setName("Test Bar");

        activeEvent = Event.builder()
                .id(10L)
                .bar(bar)
                .title("Quiz Night")
                .description("Weekly quiz")
                .startTime(FUTURE)
                .endTime(FURTHER_FUTURE)
                .category(EventCategory.QUIZ_NIGHT)
                .maxParticipants(30)
                .status(EventStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        cancelledEvent = Event.builder()
                .id(11L)
                .bar(bar)
                .title("Cancelled Event")
                .startTime(FUTURE)
                .endTime(FURTHER_FUTURE)
                .category(EventCategory.KARAOKE)
                .status(EventStatus.CANCELLED)
                .createdAt(LocalDateTime.now())
                .build();

        finishedEvent = Event.builder()
                .id(12L)
                .bar(bar)
                .title("Finished Event")
                .startTime(LocalDateTime.now().minusDays(2))
                .endTime(LocalDateTime.now().minusDays(1))
                .category(EventCategory.LIVE_MUSIC)
                .status(EventStatus.FINISHED)
                .createdAt(LocalDateTime.now().minusDays(3))
                .build();
    }

    // ── Test 1: create — happy path ───────────────────────────────────

    @Test
    void create_savesAndReturnsEvent_whenBarExistsAndTimesAreValid() {
        CreateEventRequest req = new CreateEventRequest(
                "Quiz Night", "Description", FUTURE, FURTHER_FUTURE,
                EventCategory.QUIZ_NIGHT, 30);

        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));
        when(eventRepository.save(any(Event.class))).thenReturn(activeEvent);

        EventResponse response = eventService.create(1L, req);

        assertThat(response).isNotNull();
        assertThat(response.title()).isEqualTo("Quiz Night");
        assertThat(response.barId()).isEqualTo(1L);
        assertThat(response.status()).isEqualTo(EventStatus.ACTIVE);
        verify(eventRepository).save(any(Event.class));
    }

    // ── Test 2: create — bar not found ────────────────────────────────

    @Test
    void create_throwsNotFoundException_whenBarDoesNotExist() {
        CreateEventRequest req = new CreateEventRequest(
                "Quiz Night", "Description", FUTURE, FURTHER_FUTURE,
                EventCategory.QUIZ_NIGHT, 30);

        when(barRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.create(999L, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");

        verify(eventRepository, never()).save(any());
    }

    // ── Test 3: create — end time before start time ───────────────────

    @Test
    void create_throwsIllegalArgumentException_whenEndTimeBeforeStartTime() {
        // end is intentionally BEFORE start
        CreateEventRequest req = new CreateEventRequest(
                "Quiz Night", "Description",
                FURTHER_FUTURE, FUTURE,          // start > end ← invalid
                EventCategory.QUIZ_NIGHT, 30);

        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        assertThatThrownBy(() -> eventService.create(1L, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("End time must be after start time");

        verify(eventRepository, never()).save(any());
    }

    // ── Test 4: findById — happy path ────────────────────────────────

    @Test
    void findById_returnsEventResponse_whenEventExists() {
        when(eventRepository.findByIdWithBar(10L)).thenReturn(Optional.of(activeEvent));

        EventResponse response = eventService.findById(10L);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("Quiz Night");
        assertThat(response.barName()).isEqualTo("Test Bar");
    }

    // ── Test 5: findById — not found ─────────────────────────────────

    @Test
    void findById_throwsNotFoundException_whenEventDoesNotExist() {
        when(eventRepository.findByIdWithBar(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.findById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    // ── Test 6: cancel — happy path ──────────────────────────────────

    @Test
    void cancel_setsStatusToCancelled_whenEventIsActive() {
        when(eventRepository.findByIdWithBar(10L)).thenReturn(Optional.of(activeEvent));
        when(eventRepository.save(activeEvent)).thenReturn(activeEvent);

        eventService.cancel(10L);

        assertThat(activeEvent.getStatus()).isEqualTo(EventStatus.CANCELLED);
        verify(eventRepository).save(activeEvent);
    }

    // ── Test 7: cancel — already finished ────────────────────────────

    @Test
    void cancel_throwsConflictException_whenEventIsAlreadyFinished() {
        when(eventRepository.findByIdWithBar(12L)).thenReturn(Optional.of(finishedEvent));

        assertThatThrownBy(() -> eventService.cancel(12L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("finished");
    }

    // ── Test 8: update — event is cancelled ──────────────────────────

    @Test
    void update_throwsConflictException_whenEventIsCancelled() {
        UpdateEventRequest req = new UpdateEventRequest(
                "New Title", "New desc", FUTURE, FURTHER_FUTURE,
                EventCategory.KARAOKE, 20);

        when(eventRepository.findByIdWithBar(11L)).thenReturn(Optional.of(cancelledEvent));

        assertThatThrownBy(() -> eventService.update(11L, req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("CANCELLED");
    }

    // ── Test 9: findByBarId — bar not found ──────────────────────────

    @Test
    void findByBarId_throwsNotFoundException_whenBarDoesNotExist() {
        when(barRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> eventService.findByBarId(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    // ── Test 10: update — happy path ─────────────────────────────────

    @Test
    void update_updatesAllFields_whenEventIsActive() {
        UpdateEventRequest req = new UpdateEventRequest(
                "Updated Title", "Updated desc", FUTURE, FURTHER_FUTURE,
                EventCategory.KARAOKE, 50);

        when(eventRepository.findByIdWithBar(10L)).thenReturn(Optional.of(activeEvent));
        when(eventRepository.save(activeEvent)).thenReturn(activeEvent);

        eventService.update(10L, req);

        assertThat(activeEvent.getTitle()).isEqualTo("Updated Title");
        assertThat(activeEvent.getDescription()).isEqualTo("Updated desc");
        assertThat(activeEvent.getCategory()).isEqualTo(EventCategory.KARAOKE);
        assertThat(activeEvent.getMaxParticipants()).isEqualTo(50);
        verify(eventRepository).save(activeEvent);
    }

    // ── Test 11: cancel — event not found ────────────────────────────

    @Test
    void cancel_throwsNotFoundException_whenEventDoesNotExist() {
        when(eventRepository.findByIdWithBar(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.cancel(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    // ── Test 12: findAllActive ────────────────────────────────────────

    @Test
    void findAllActive_returnsOnlyActiveEvents() {
        when(eventRepository.findByStatusWithBar(EventStatus.ACTIVE))
                .thenReturn(List.of(activeEvent));

        List<EventResponse> results = eventService.findAllActive();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).status()).isEqualTo(EventStatus.ACTIVE);
        assertThat(results.get(0).title()).isEqualTo("Quiz Night");
    }
}
