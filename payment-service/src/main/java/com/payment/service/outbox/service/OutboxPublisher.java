package com.payment.service.outbox.service;

import com.payment.service.outbox.domain.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publish (OutboxEvent event)
        throws ExecutionException, InterruptedException{
        kafkaTemplate.send(
                "payment-events",
                event.getAggregateId().toString(),
                event.getPayload().toString()
        ).get();
    }
}
