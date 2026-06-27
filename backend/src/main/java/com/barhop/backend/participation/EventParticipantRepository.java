package com.barhop.backend.participation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventParticipantRepository extends JpaRepository<EventParticipant, Long> {

    Optional<EventParticipant> findByEventIdAndUserId(Long eventId, Long userId);

    long countByEventIdAndStatus(Long eventId, ParticipationStatus status);

    List<EventParticipant> findByEventIdAndStatusNotOrderByJoinedAtAsc(
            Long eventId,
            ParticipationStatus status
    );

    List<EventParticipant> findByUserIdAndStatusNotOrderByJoinedAtDesc(
            Long userId,
            ParticipationStatus status
    );
}