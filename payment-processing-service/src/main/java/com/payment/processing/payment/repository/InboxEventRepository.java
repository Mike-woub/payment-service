package com.payment.processing.payment.repository;

import com.payment.processing.payment.domain.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface InboxEventRepository extends JpaRepository<InboxEvent, UUID> {
    @Modifying
    @Query(value = """
            INSERT INTO inbox_events (
                event_id,
                event_type,
                aggregate_id,
                status,
                received_at,
                attempts
            )
            VALUES (
                :eventId,
                :eventType,
                :aggregateId,
                'RECEIVED',
                NOW(),
                0
            )
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("eventId") UUID eventId,
            @Param("eventType") String eventType,
            @Param("aggregateId") UUID aggregateId
    );

    @Modifying
    @Query(value = """
        UPDATE inbox_events
        SET status = 'PROCESSING',
            claim_token = :claimToken,
            locked_until = :lockedUntil,
            attempts = attempts + 1
        WHERE event_id = :eventId
          AND (
              status IN ('RECEIVED', 'FAILED')
              OR (
                  status = 'PROCESSING'
                  AND locked_until < NOW()
              )
          )
        """, nativeQuery = true)
    int claimEvent(
            @Param("eventId") UUID eventId,
            @Param("claimToken") UUID claimToken,
            @Param("lockedUntil") Instant lockedUntil
    );

    @Modifying
    @Query(value = """
        UPDATE inbox_events
        SET status = 'PROCESSED',
            processed_at = NOW(),
            locked_until = NULL,
            claim_token = NULL,
            last_error = NULL
        WHERE event_id = :eventId
          AND status = 'PROCESSING'
          AND claim_token = :claimToken
        """, nativeQuery = true)
    int markAsProcessed(
            @Param("eventId") UUID eventId,
            @Param("claimToken") UUID claimToken
    );

    @Modifying
    @Query(value = """
        UPDATE inbox_events
        SET status = 'FAILED',
            locked_until = NULL,
            claim_token = NULL,
            last_error = :error
        WHERE event_id = :eventId
          AND status = 'PROCESSING'
          AND claim_token = :claimToken
        """, nativeQuery = true)
    int markAsFailed(
            @Param("eventId") UUID eventId,
            @Param("claimToken") UUID claimToken,
            @Param("error") String error
    );
}
