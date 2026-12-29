package com.payment.processing.payment.service;

import com.payment.processing.payment.repository.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentEventExecutionService {

    private final InboxEventRepository inboxEventRepository;
    private final SimulatedPaymentProcessor simulatedPaymentProcessor;

    @Transactional
    public void execute(
            UUID eventId,
            UUID paymentId,
            UUID claimToken
    ) {
        simulatedPaymentProcessor.process(eventId, paymentId);

        int updated = inboxEventRepository.markAsProcessed(
                eventId,
                claimToken
        );

        if (updated != 1) {
            throw new IllegalStateException(
                    "Event claim lost before completion: " + eventId
            );
        }
    }
}