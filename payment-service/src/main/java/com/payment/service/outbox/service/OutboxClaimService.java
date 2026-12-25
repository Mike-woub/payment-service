package com.payment.service.outbox.service;

import com.payment.service.outbox.domain.OutboxEvent;
import com.payment.service.outbox.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxClaimService {
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public List<OutboxEvent> claimDueEvents(){
        UUID claimToken = UUID.randomUUID();
        Instant now = Instant.now();
        Instant lockedUntil =now.plusSeconds(60);
       List<OutboxEvent> events = outboxEventRepository.claimDueEvents(Instant.now(),10);

        for (OutboxEvent event : events) {
            event.claim(claimToken, lockedUntil, now);
        }
        return outboxEventRepository.saveAll(events);
    }
}
