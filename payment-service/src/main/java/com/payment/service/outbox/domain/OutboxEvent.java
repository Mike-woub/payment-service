package com.payment.service.outbox.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "outbox_events")
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column (name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column (name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column (name = "aggregate_type", nullable = false)
    private String  aggregateType;

    @Column (name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private EventType  eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private JsonNode payload;

    @Column (name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private EventStatus status = EventStatus.PENDING;

    @Column (name = "attempts", nullable = false)
    private Integer  attempts = 0;

    @Column (name = "next_attempt_at", nullable = false)
    private Instant  nextAttemptAt;

    @Column (name = "published_at")
    private Instant  publishedAt;

    @Column (name = "last_error")
    private String lastError;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "claim_token")
    private UUID claimToken;

    @CreationTimestamp
    @Column (name = "created_at", nullable = false)
    private Instant createdAt;


    public static OutboxEvent create(
            UUID aggregateId,
            String aggregateType,
            EventType eventType,
            JsonNode payload
    ) {
        Objects.requireNonNull(aggregateId, "Aggregate ID is required");
        Objects.requireNonNull(aggregateType, "Aggregate type is required");
        Objects.requireNonNull(eventType, "Event type is required");
        Objects.requireNonNull(payload, "Payload is required");

        if (aggregateType.isBlank()) {
            throw new IllegalArgumentException("Aggregate type cannot be blank");
        }

        OutboxEvent event = new OutboxEvent();

        event.aggregateId = aggregateId;
        event.aggregateType = aggregateType;
        event.eventType = eventType;
        event.payload = payload;
        event.status = EventStatus.PENDING;
        event.attempts = 0;
        event.nextAttemptAt = Instant.now();

        return event;
    }

    public void markAsPublished(){
        if (this.status != EventStatus.PENDING){
            throw new IllegalStateException("Only Pending events can be published");
        }
        this.status = EventStatus.PUBLISHED;
        this.lastError=null;
        this.publishedAt=Instant.now();
        clearClaim();
    }
    public void recordPublishFailure(String error){
        if (this.status != EventStatus.PENDING){
            throw new IllegalStateException("Only PENDING events can record a failure");
        }
        if(error ==  null || error.isBlank()){
            throw new IllegalArgumentException("Error message is required");
        }
        this.lastError=error;
        this.attempts++;
        clearClaim();
    }

    public void scheduleRetry(Instant retryTime) {
        if (this.status != EventStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING events can be scheduled for retry"
            );
        }

        this.nextAttemptAt = Objects.requireNonNull(
                retryTime,
                "Retry time is required"
        );
    }

    public void claim(UUID claimToken, Instant lockedUntil, Instant now) {
        if (this.status != EventStatus.PENDING) {
            throw new IllegalStateException("Only PENDING events can be claimed");
        }
        Objects.requireNonNull(claimToken, "Claim token is required");
        Objects.requireNonNull(lockedUntil, "Lock expiration is required");
        Objects.requireNonNull(now, "Current time is required");
        if (this.claimToken != null && this.lockedUntil != null
                && this.lockedUntil.isAfter(now)) {
            throw new IllegalStateException("Event is already claimed");
        }

        this.claimToken = claimToken;
        this.lockedUntil = lockedUntil;
    }

    public void clearClaim() {
        this.claimToken = null;
        this.lockedUntil = null;
    }

}
