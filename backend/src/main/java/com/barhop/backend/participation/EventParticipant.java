package com.barhop.backend.participation;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "event_participants",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_event_participant", columnNames = {"event_id", "user_id"})
        }
)
public class EventParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParticipationStatus status;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    protected EventParticipant() {
    }

    public EventParticipant(Long eventId, Long userId, ParticipationStatus status) {
        this.eventId = eventId;
        this.userId = userId;
        this.status = status;
        this.joinedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getEventId() {
        return eventId;
    }

    public Long getUserId() {
        return userId;
    }

    public ParticipationStatus getStatus() {
        return status;
    }

    public Instant getJoinedAt() {
        return joinedAt;
    }

    public void setStatus(ParticipationStatus status) {
        this.status = status;
    }

    public void setJoinedAt(Instant joinedAt) {
        this.joinedAt = joinedAt;
    }
}