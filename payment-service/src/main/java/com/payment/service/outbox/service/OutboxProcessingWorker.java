package com.payment.service.outbox.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OutboxProcessingWorker {
    private final OutboxClaimService outboxClaimService;
    private final OutboxPublisher outboxPublisher;
    private final OutboxCompletionService outboxCompletionService;
    private final OutboxRetryPolicy outboxRetryPolicy;

    @Scheduled(fixedDelay = 1000)
    public void processPendingEvents() {

        var events = outboxClaimService.claimDueEvents();

        for (var event : events) {

            try {
                outboxPublisher.publish(event);

            } catch (Exception exception) {

                var delay = outboxRetryPolicy.calculateDelay(
                        event.getAttempts() + 1
                );

                var nextAttempt = Instant.now().plus(delay);

                outboxCompletionService.markAsFailed(
                        event.getId(),
                        event.getClaimToken(),
                        exception.getMessage(),
                        nextAttempt
                );

                continue;
            }

            outboxCompletionService.markAsPublished(
                    event.getId(),
                    event.getClaimToken()
            );
        }
    }

}
