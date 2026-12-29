package com.payment.processing.payment.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inbox_events")
@Getter
@NoArgsConstructor
public class InboxEvent {

    @Id
    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InboxEventStatus status;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "claim_token")
    private UUID claimToken;

    @Column(name = "last_error")
    private String lastError;

    public static InboxEvent create(
            UUID eventId,
            String eventType,
            UUID aggregateId
    ) {
        InboxEvent event = new InboxEvent();

        event.eventId = eventId;
        event.eventType = eventType;
        event.aggregateId = aggregateId;
        event.status = InboxEventStatus.RECEIVED;
        event.receivedAt = Instant.now();
        event.attempts = 0;

        return event;
    }
}