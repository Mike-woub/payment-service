package com.payment.service.outbox.service;

import com.payment.service.outbox.domain.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {
    private static final String Topic = "payment-events";
    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publish (OutboxEvent event)
        throws ExecutionException, InterruptedException{
        ProducerRecord<String, String> record = new ProducerRecord<>(Topic, event.getAggregateId().toString(), event.getPayload().toString());
        record.headers().add(
                new RecordHeader(
                        "eventId",
                        event.getId().toString().getBytes(StandardCharsets.UTF_8)
                )
        );
        record.headers().add(new RecordHeader("eventType", event.getEventType().name().getBytes(StandardCharsets.UTF_8)));

        kafkaTemplate.send(record).get();
    }
}
