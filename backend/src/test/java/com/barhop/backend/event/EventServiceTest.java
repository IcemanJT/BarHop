package com.barhop.backend.event;

import com.barhop.backend.auth.AuthPrincipal;
import com.barhop.backend.bar.Bar;
import com.barhop.backend.bar.BarRepository;
import com.barhop.backend.event.dto.CreateEventRequest;
import com.barhop.backend.event.dto.EventResponse;
import com.barhop.backend.event.dto.UpdateEventRequest;
import com.barhop.backend.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private BarRepository barRepository;

    @InjectMocks
    private EventService eventService;

    private Bar bar;
    private Event activeEvent;

    private final LocalDateTime FUTURE_START = LocalDateTime.now().plusDays(7);
    private final LocalDateTime FUTURE_END   = LocalDateTime.now().plusDays(7).plusHours(2);

    @BeforeEach
    void setUp() {
        bar = new Bar();
        bar.setId(1L);
        bar.setName("Demo Bar");
        bar.setAddress("Rynek Główny 1, Kraków");
        bar.setLatitude(new BigDecimal("50.061430"));
        bar.setLongitude(new BigDecimal("19.936580"));
        bar.setOwnerId(2L);
        bar.setCreatedAt(LocalDateTime.now());

        activeEvent = buildEvent(1L, bar, "Quiz Night", EventStatus.ACTIVE,
                FUTURE_START, FUTURE_END, "QUIZ_NIGHT", 30);
    }

    private Event buildEvent(Long id, Bar eventBar, String title, EventStatus status,
                             LocalDateTime start, LocalDateTime end,
                             String category, int maxParticipants) {
        Event e = new Event();
        e.setId(id);
        e.setBar(eventBar);
        e.setTitle(title);
        e.setStatus(status);
        e.setStartTime(start);
        e.setEndTime(end);
        e.setCategory(category);
        e.setMaxParticipants(maxParticipants);
        e.setCreatedAt(LocalDateTime.now());
        return e;
    }

    private CreateEventRequest createRequest(LocalDateTime start, LocalDateTime end) {
        return new CreateEventRequest("Quiz Night", "Opis", start, end, "QUIZ_NIGHT", 30);
    }

    private UpdateEventRequest updateRequest(LocalDateTime start, LocalDateTime end) {
        return new UpdateEventRequest("Nowy tytuł", "Nowy opis", start, end, "KARAOKE", 20);
    }

    private AuthPrincipal barOwner() {
        return new AuthPrincipal(2L, "owner@example.com", "Owner", UserRole.BAR_OWNER);
    }

    private AuthPrincipal admin() {
        return new AuthPrincipal(3L, "admin@example.com", "Admin", UserRole.ADMIN);
    }

    private AuthPrincipal regularUser() {
        return new AuthPrincipal(5L, "user@example.com", "User", UserRole.USER);
    }

    @Test
    void findAllActive_returnsMappedResponses() {
        when(eventRepository.findByStatusWithBar(EventStatus.ACTIVE))
                .thenReturn(List.of(activeEvent));

        List<EventResponse> result = eventService.findAllActive();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).title()).isEqualTo("Quiz Night");
        assertThat(result.get(0).barId()).isEqualTo(1L);
        assertThat(result.get(0).barName()).isEqualTo("Demo Bar");
    }

    @Test
    void findAllActive_returnsEmptyList_whenNoEvents() {
        when(eventRepository.findByStatusWithBar(EventStatus.ACTIVE)).thenReturn(List.of());

        assertThat(eventService.findAllActive()).isEmpty();
    }

    @Test
    void findById_returnsResponse_whenEventExists() {
        when(eventRepository.findByIdWithBar(1L)).thenReturn(Optional.of(activeEvent));

        EventResponse result = eventService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Quiz Night");
        assertThat(result.status()).isEqualTo(EventStatus.ACTIVE);
    }

    @Test
    void findById_throws404_whenEventNotFound() {
        when(eventRepository.findByIdWithBar(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findByBarId_returnsEvents_whenBarExists() {
        when(barRepository.existsById(1L)).thenReturn(true);
        when(eventRepository.findByBarIdWithBar(1L)).thenReturn(List.of(activeEvent));

        List<EventResponse> result = eventService.findByBarId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).barId()).isEqualTo(1L);
    }

    @Test
    void findByBarId_throws404_whenBarNotFound() {
        when(barRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> eventService.findByBarId(99L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findByBarId_returnsEmptyList_whenBarHasNoEvents() {
        when(barRepository.existsById(1L)).thenReturn(true);
        when(eventRepository.findByBarIdWithBar(1L)).thenReturn(List.of());

        assertThat(eventService.findByBarId(1L)).isEmpty();
    }

    @Test
    void search_filtersbyCategory() {
        when(eventRepository.search("QUIZ_NIGHT", null, null, null, EventStatus.ACTIVE))
                .thenReturn(List.of(activeEvent));

        List<EventResponse> result = eventService.search("QUIZ_NIGHT", null, null, EventStatus.ACTIVE);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).category()).isEqualTo("QUIZ_NIGHT");
    }

    @Test
    void search_returnsEmpty_whenNoMatch() {
        when(eventRepository.search("KARAOKE", null, null, null, EventStatus.ACTIVE)).thenReturn(List.of());

        assertThat(eventService.search("KARAOKE", null, null, EventStatus.ACTIVE)).isEmpty();
    }

    @Test
    void search_filtersbyDate_setsCorrectDayRange() {
        java.time.LocalDate date = java.time.LocalDate.of(2026, 7, 10);
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        when(eventRepository.search(null, null, dayStart, dayEnd, EventStatus.ACTIVE)).thenReturn(List.of());

        eventService.search(null, date, null, EventStatus.ACTIVE);

        verify(eventRepository).search(null, null, dayStart, dayEnd, EventStatus.ACTIVE);
    }

    @Test
    void search_withCancelledStatus_passesCancelledToRepository() {
        Event cancelledEvent = buildEvent(5L, bar, "Odwołany", EventStatus.CANCELLED,
                FUTURE_START, FUTURE_END, "OTHER", 10);

        when(eventRepository.search(null, null, null, null, EventStatus.CANCELLED))
                .thenReturn(List.of(cancelledEvent));

        List<EventResponse> result = eventService.search(null, null, null, EventStatus.CANCELLED);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).status()).isEqualTo(EventStatus.CANCELLED);
        verify(eventRepository).search(null, null, null, null, EventStatus.CANCELLED);
    }

    @Test
    void create_savesEventAndReturnsResponse() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));
        when(eventRepository.save(any(Event.class))).thenReturn(activeEvent);

        EventResponse result = eventService.create(1L, createRequest(FUTURE_START, FUTURE_END), barOwner());

        assertThat(result).isNotNull();
        assertThat(result.title()).isEqualTo("Quiz Night");
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void create_throws404_whenBarNotFound() {
        when(barRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.create(99L, createRequest(FUTURE_START, FUTURE_END), barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");

        verify(eventRepository, never()).save(any());
    }

    @Test
    void create_throws400_whenEndTimeBeforeStartTime() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        LocalDateTime start = FUTURE_START;
        LocalDateTime end = FUTURE_START.minusHours(1);

        assertThatThrownBy(() -> eventService.create(1L, createRequest(start, end), barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("End time must be after start time");
    }

    @Test
    void create_throws400_whenStartTimeInPast() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        LocalDateTime pastStart = LocalDateTime.now().minusDays(1);
        LocalDateTime pastEnd   = LocalDateTime.now().minusHours(1);

        assertThatThrownBy(() -> eventService.create(1L, createRequest(pastStart, pastEnd), barOwner()))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void create_throws401_whenUserNotAuthenticated() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));

        assertThatThrownBy(() -> eventService.create(1L, createRequest(FUTURE_START, FUTURE_END), null))
                .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("Authentication required");

        verify(eventRepository, never()).save(any());
    }

    @Test
    void create_allowsRegularUser() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));
        when(eventRepository.save(any(Event.class))).thenReturn(activeEvent);

        EventResponse result = eventService.create(1L, createRequest(FUTURE_START, FUTURE_END), regularUser());

        assertThat(result.title()).isEqualTo("Quiz Night");
    }

    @Test
    void create_allowsAdminEvenWhenNotOwner() {
        when(barRepository.findById(1L)).thenReturn(Optional.of(bar));
        when(eventRepository.save(any(Event.class))).thenReturn(activeEvent);

        EventResponse result = eventService.create(1L, createRequest(FUTURE_START, FUTURE_END), admin());

        assertThat(result.title()).isEqualTo("Quiz Night");
    }

    @Test
    void update_updatesFieldsAndReturnsResponse() {
        Event updatedEvent = buildEvent(1L, bar, "Nowy tytuł", EventStatus.ACTIVE,
                FUTURE_START, FUTURE_END, "KARAOKE", 20);

        when(eventRepository.findByIdWithBar(1L)).thenReturn(Optional.of(activeEvent));
        when(eventRepository.save(activeEvent)).thenReturn(updatedEvent);

        EventResponse result = eventService.update(1L, updateRequest(FUTURE_START, FUTURE_END), barOwner());

        assertThat(activeEvent.getTitle()).isEqualTo("Nowy tytuł");
        assertThat(activeEvent.getCategory()).isEqualTo("KARAOKE");
        assertThat(activeEvent.getMaxParticipants()).isEqualTo(20);
        verify(eventRepository).save(activeEvent);
    }

    @Test
    void update_throws404_whenEventNotFound() {
        when(eventRepository.findByIdWithBar(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.update(99L, updateRequest(FUTURE_START, FUTURE_END), barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_throws409_whenEventCancelled() {
        Event cancelled = buildEvent(2L, bar, "Old", EventStatus.CANCELLED,
                FUTURE_START, FUTURE_END, "OTHER", 10);

        when(eventRepository.findByIdWithBar(2L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> eventService.update(2L, updateRequest(FUTURE_START, FUTURE_END), barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("CANCELLED");
    }

    @Test
    void update_throws409_whenEventFinished() {
        Event finished = buildEvent(3L, bar, "Old", EventStatus.FINISHED,
                FUTURE_START, FUTURE_END, "OTHER", 10);

        when(eventRepository.findByIdWithBar(3L)).thenReturn(Optional.of(finished));

        assertThatThrownBy(() -> eventService.update(3L, updateRequest(FUTURE_START, FUTURE_END), barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("FINISHED");
    }

    @Test
    void update_throws400_whenEndTimeBeforeStartTime() {
        when(eventRepository.findByIdWithBar(1L)).thenReturn(Optional.of(activeEvent));

        LocalDateTime start = FUTURE_START;
        LocalDateTime end   = FUTURE_START.minusMinutes(30);

        assertThatThrownBy(() -> eventService.update(1L, updateRequest(start, end), barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("End time must be after start time");
    }

    @Test
    void cancel_setsStatusToCancelled() {
        when(eventRepository.findByIdWithBar(1L)).thenReturn(Optional.of(activeEvent));
        when(eventRepository.save(activeEvent)).thenReturn(activeEvent);

        eventService.cancel(1L, barOwner());

        assertThat(activeEvent.getStatus()).isEqualTo(EventStatus.CANCELLED);
        verify(eventRepository).save(activeEvent);
    }

    @Test
    void cancel_throws404_whenEventNotFound() {
        when(eventRepository.findByIdWithBar(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.cancel(99L, barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("99");
    }

    @Test
    void cancel_throws409_whenEventAlreadyFinished() {
        Event finished = buildEvent(4L, bar, "Finished", EventStatus.FINISHED,
                FUTURE_START, FUTURE_END, "OTHER", 10);

        when(eventRepository.findByIdWithBar(4L)).thenReturn(Optional.of(finished));

        assertThatThrownBy(() -> eventService.cancel(4L, barOwner()))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("already finished");
    }

    @Test
    void cancel_canCancelAlreadyCancelledEvent_isIdempotent() {
        Event cancelled = buildEvent(5L, bar, "Cancelled", EventStatus.CANCELLED,
                FUTURE_START, FUTURE_END, "OTHER", 10);

        when(eventRepository.findByIdWithBar(5L)).thenReturn(Optional.of(cancelled));
        when(eventRepository.save(cancelled)).thenReturn(cancelled);

        assertThatCode(() -> eventService.cancel(5L, barOwner())).doesNotThrowAnyException();
    }
}