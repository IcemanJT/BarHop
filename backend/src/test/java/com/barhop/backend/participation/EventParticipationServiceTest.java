package com.barhop.backend.participation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventParticipationServiceTest {

    private static final Long EVENT_ID = 1L;
    private static final Long USER_ID = 100L;

    @Mock
    private EventParticipantRepository repository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private EventParticipationService service;

    private EventParticipant joinedParticipant;

    @BeforeEach
    void setUp() {
        joinedParticipant = new EventParticipant(EVENT_ID, USER_ID, ParticipationStatus.JOINED);
    }

    @Test
    void joinEvent_savesParticipantAsJoined_whenSpotsAvailable() {
        // given
        stubEventInfo(EVENT_ID, "ACTIVE", 3);
        when(repository.findByEventIdAndUserId(EVENT_ID, USER_ID)).thenReturn(Optional.empty());
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.JOINED)).thenReturn(1L);
        when(repository.save(any(EventParticipant.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        ParticipationDto result = service.joinEvent(EVENT_ID, USER_ID);

        // then
        assertThat(result.status()).isEqualTo(ParticipationStatus.JOINED);
        ArgumentCaptor<EventParticipant> captor = ArgumentCaptor.forClass(EventParticipant.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEventId()).isEqualTo(EVENT_ID);
        assertThat(captor.getValue().getUserId()).isEqualTo(USER_ID);
        assertThat(captor.getValue().getStatus()).isEqualTo(ParticipationStatus.JOINED);
    }

    @Test
    void joinEvent_putsUserOnWaitlist_whenEventIsFull() {
        // given
        stubEventInfo(EVENT_ID, "ACTIVE", 2);
        when(repository.findByEventIdAndUserId(EVENT_ID, USER_ID)).thenReturn(Optional.empty());
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.JOINED)).thenReturn(2L);
        when(repository.save(any(EventParticipant.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        ParticipationDto result = service.joinEvent(EVENT_ID, USER_ID);

        // then
        assertThat(result.status()).isEqualTo(ParticipationStatus.WAITLIST);
    }

    @Test
    void joinEvent_throws400_whenEventCancelled() {
        // given
        stubEventInfo(EVENT_ID, "CANCELLED", 3);

        // when / then
        assertThatThrownBy(() -> service.joinEvent(EVENT_ID, USER_ID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("cancelled or finished");
        verify(repository, never()).save(any());
    }

    @Test
    void joinEvent_throws400_whenEventFinished() {
        // given
        stubEventInfo(EVENT_ID, "FINISHED", 3);

        // when / then
        assertThatThrownBy(() -> service.joinEvent(EVENT_ID, USER_ID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("cancelled or finished");
        verify(repository, never()).save(any());
    }

    @Test
    void joinEvent_throws404_whenEventDoesNotExist() {
        // given
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(EVENT_ID)))
                .thenReturn(List.of());

        // when / then
        assertThatThrownBy(() -> service.joinEvent(EVENT_ID, USER_ID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Event not found");
    }

    @Test
    void joinEvent_throws409_whenUserAlreadyJoined() {
        // given
        stubEventInfo(EVENT_ID, "ACTIVE", 3);
        when(repository.findByEventIdAndUserId(EVENT_ID, USER_ID))
                .thenReturn(Optional.of(joinedParticipant));

        // when / then
        assertThatThrownBy(() -> service.joinEvent(EVENT_ID, USER_ID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("already participates");
        verify(repository, never()).save(any());
    }

    @Test
    void joinEvent_reactivatesParticipation_whenUserPreviouslyLeft() {
        // given
        EventParticipant left = new EventParticipant(EVENT_ID, USER_ID, ParticipationStatus.LEFT);
        stubEventInfo(EVENT_ID, "ACTIVE", 3);
        when(repository.findByEventIdAndUserId(EVENT_ID, USER_ID)).thenReturn(Optional.of(left));
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.JOINED)).thenReturn(0L);
        when(repository.save(left)).thenAnswer(inv -> inv.getArgument(0));

        // when
        ParticipationDto result = service.joinEvent(EVENT_ID, USER_ID);

        // then
        assertThat(result.status()).isEqualTo(ParticipationStatus.JOINED);
        assertThat(left.getStatus()).isEqualTo(ParticipationStatus.JOINED);
        verify(repository).save(left);
    }

    @Test
    void leaveEvent_marksParticipationAsLeft() {
        // given
        when(repository.findByEventIdAndUserId(EVENT_ID, USER_ID))
                .thenReturn(Optional.of(joinedParticipant));
        when(repository.save(joinedParticipant)).thenAnswer(inv -> inv.getArgument(0));

        // when
        ParticipationDto result = service.leaveEvent(EVENT_ID, USER_ID);

        // then
        assertThat(result.status()).isEqualTo(ParticipationStatus.LEFT);
        assertThat(joinedParticipant.getStatus()).isEqualTo(ParticipationStatus.LEFT);
        verify(repository).save(joinedParticipant);
    }

    @Test
    void leaveEvent_throws404_whenNoParticipationExists() {
        // given
        when(repository.findByEventIdAndUserId(EVENT_ID, USER_ID)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> service.leaveEvent(EVENT_ID, USER_ID))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Participation not found");
    }

    @Test
    void getParticipants_returnsActiveParticipantsMapped() {
        // given
        EventParticipant other = new EventParticipant(EVENT_ID, 200L, ParticipationStatus.WAITLIST);
        when(repository.findByEventIdAndStatusNotOrderByJoinedAtAsc(EVENT_ID, ParticipationStatus.LEFT))
                .thenReturn(List.of(joinedParticipant, other));

        // when
        List<ParticipationDto> result = service.getParticipants(EVENT_ID);

        // then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(ParticipationDto::userId).containsExactly(USER_ID, 200L);
    }

    @Test
    void getMyParticipations_returnsUsersParticipationsMapped() {
        // given
        when(repository.findByUserIdAndStatusNotOrderByJoinedAtDesc(USER_ID, ParticipationStatus.LEFT))
                .thenReturn(List.of(joinedParticipant));

        // when
        List<ParticipationDto> result = service.getMyParticipations(USER_ID);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).eventId()).isEqualTo(EVENT_ID);
    }

    @Test
    void getCapacity_reportsAvailableSpots_whenNotFull() {
        // given
        stubEventInfo(EVENT_ID, "ACTIVE", 3);
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.JOINED)).thenReturn(1L);
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.WAITLIST)).thenReturn(0L);

        // when
        CapacityDto capacity = service.getCapacity(EVENT_ID);

        // then
        assertThat(capacity.maxParticipants()).isEqualTo(3);
        assertThat(capacity.joinedCount()).isEqualTo(1L);
        assertThat(capacity.availableSpots()).isEqualTo(2L);
        assertThat(capacity.full()).isFalse();
    }

    @Test
    void getCapacity_reportsFull_whenJoinedReachesMax() {
        // given
        stubEventInfo(EVENT_ID, "ACTIVE", 2);
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.JOINED)).thenReturn(2L);
        when(repository.countByEventIdAndStatus(EVENT_ID, ParticipationStatus.WAITLIST)).thenReturn(1L);

        // when
        CapacityDto capacity = service.getCapacity(EVENT_ID);

        // then
        assertThat(capacity.availableSpots()).isEqualTo(0L);
        assertThat(capacity.waitlistCount()).isEqualTo(1L);
        assertThat(capacity.full()).isTrue();
    }

    // Drives the mocked JdbcTemplate through the service's real RowMapper against a
    // stubbed ResultSet, so we never touch the private EventInfo record.
    @SuppressWarnings("unchecked")
    private void stubEventInfo(Long eventId, String status, int maxParticipants) {
        when(jdbcTemplate.query(anyString(), any(RowMapper.class), eq(eventId)))
                .thenAnswer(invocation -> {
                    RowMapper<Object> mapper = invocation.getArgument(1);
                    ResultSet rs = mock(ResultSet.class);
                    when(rs.getLong("id")).thenReturn(eventId);
                    when(rs.getString("status")).thenReturn(status);
                    when(rs.getInt("max_participants")).thenReturn(maxParticipants);
                    return List.of(mapper.mapRow(rs, 0));
                });
    }
}
