package com.payment.processing.payment.service;

import com.payment.processing.payment.repository.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InboxFailureService {

    private final InboxEventRepository inboxEventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(UUID eventId, UUID claimToken, String error) {
        String safeError = error == null
                ? "Unknown processing error"
                : error.substring(0, Math.min(error.length(), 2000));

        int updated = inboxEventRepository.markAsFailed(
                eventId,
                claimToken,
                safeError
        );

        if (updated != 1) {
            throw new IllegalStateException(
                    "Could not record failure for event: " + eventId
            );
        }
    }
}