package com.payment.processing.payment.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentEventProcessingService {

    private final InboxClaimService inboxClaimService;
    private final PaymentEventExecutionService executionService;
    private final InboxFailureService inboxFailureService;

    public void process(
            UUID eventId,
            String eventType,
            UUID paymentId
    ) {

        // 1. Register and claim the event
        UUID claimToken = inboxClaimService.registerAndClaim(
                eventId,
                eventType,
                paymentId
        );

        // 2. Skip if another worker owns it or it was already processed
        if (claimToken == null) {
            log.info("Event already claimed or processed: {}", eventId);
            return;
        }

        try {
            // 3. Execute the business operation
            executionService.execute(
                    eventId,
                    paymentId,
                    claimToken
            );

            log.info("Payment event processed successfully: {}", eventId);

        } catch (Exception exception) {

            log.error("Payment event processing failed: {}", eventId, exception);

            // 4. Record failure in a separate transaction
            inboxFailureService.markFailed(
                    eventId,
                    claimToken,
                    exception.getMessage()
            );

            // 5. Propagate exception to Kafka error handler
            throw exception;
        }
    }
}