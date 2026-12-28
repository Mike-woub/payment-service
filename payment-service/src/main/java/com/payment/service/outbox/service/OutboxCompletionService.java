package com.payment.service.outbox.service;

import com.payment.service.outbox.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxCompletionService {
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public void markAsPublished(UUID eventId, UUID claimToken){
        int updated = outboxEventRepository.markAsPublished(eventId, claimToken);
        if (updated == 0){
            throw new IllegalStateException(
                    "Event was not published because the claim is no longer owned"
            );
        }
    }

    @Transactional
    public void markAsFailed(UUID eventId, UUID claimToken, String error, Instant nextAttempt){
        int updated = outboxEventRepository.markAsFailed(nextAttempt,claimToken, error, eventId);

        if (updated == 0){
            throw new IllegalStateException("Event was not marked as failed because the claim is no longer owned");
        }

    }
}
