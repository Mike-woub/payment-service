package com.payment.processing.payment.service;

import com.payment.processing.payment.repository.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InboxClaimService {

    private static final long LOCK_DURATION_SECONDS = 60;

    private final InboxEventRepository inboxEventRepository;

    @Transactional
    public UUID registerAndClaim(
            UUID eventId,
            String eventType,
            UUID aggregateId
    ) {
        inboxEventRepository.insertIfAbsent(
                eventId,
                eventType,
                aggregateId
        );

        UUID claimToken = UUID.randomUUID();

        Instant lockedUntil = Instant.now()
                .plusSeconds(LOCK_DURATION_SECONDS);

        int claimed = inboxEventRepository.claimEvent(
                eventId,
                claimToken,
                lockedUntil
        );

        return claimed == 1 ? claimToken : null;
    }
}