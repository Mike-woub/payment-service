package com.payment.service.outbox.repository;
import com.payment.service.outbox.domain.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {
    @Query(value = """
        SELECT *
        FROM outbox_events
        WHERE status = 'PENDING'
          AND next_attempt_at <= :now
          AND (locked_until IS NULL OR locked_until <= :now)
        ORDER BY created_at ASC
        LIMIT :batchSize
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxEvent> claimDueEvents(
            @Param("now") Instant now,
            @Param("batchSize") int batchSize
    );

    @Modifying
    @Query(value = """
        UPDATE outbox_events
        SET status = 'PUBLISHED',
            published_at = NOW(),
            last_error = NULL,
            claim_token = NULL,
            locked_until = NULL
        WHERE id = :eventId
          AND status = 'PENDING'
          AND claim_token = :claimToken
        """, nativeQuery = true)
    int markAsPublished(
            @Param("eventId") UUID eventId,
            @Param("claimToken") UUID claimToken
    );


    @Modifying
    @Query(value = """
        UPDATE outbox_events
        SET attempts = attempts + 1,
            last_error = :error,
            next_attempt_at = :nextAttempt,
            claim_token = NULL,
            locked_until = NULL
        WHERE id = :eventId
          AND status = 'PENDING'
          AND claim_token = :claimToken
        """, nativeQuery = true)
    int markAsFailed(
            @Param("nextAttempt") Instant nextAttempt,
            @Param("claimToken") UUID claimToken,
            @Param("error") String error,
            @Param("eventId") UUID eventId
    );





}
