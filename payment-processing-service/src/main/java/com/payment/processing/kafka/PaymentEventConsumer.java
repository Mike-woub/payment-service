package com.payment.processing.kafka;

import com.payment.processing.payment.event.PaymentCreatedEvent;
import com.payment.processing.payment.service.PaymentEventProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;
    private final PaymentEventProcessingService processingService;

    @KafkaListener(
            topics = "payment-events",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(ConsumerRecord<String, String> record)
            throws Exception {

        Header eventIdHeader = record.headers().lastHeader("eventId");
        Header eventTypeHeader = record.headers().lastHeader("eventType");

        if (eventIdHeader == null || eventTypeHeader == null) {
            throw new IllegalArgumentException(
                    "Required event headers are missing"
            );
        }

        UUID eventId = UUID.fromString(
                new String(eventIdHeader.value(), StandardCharsets.UTF_8)
        );

        String eventType = new String(
                eventTypeHeader.value(), StandardCharsets.UTF_8
        );

        PaymentCreatedEvent event = objectMapper.readValue(
                record.value(),
                PaymentCreatedEvent.class
        );

        UUID paymentId = UUID.fromString(event.paymentId());

        if (!paymentId.toString().equals(record.key())) {
            throw new IllegalArgumentException(
                    "Kafka key does not match payment ID"
            );
        }

        if (!event.eventType().equals(eventType)) {
            throw new IllegalArgumentException(
                    "Event type does not match header"
            );
        }

        if (!"PAYMENT_CREATED".equals(eventType)) {
            throw new IllegalArgumentException(
                    "Unsupported event type: " + eventType
            );
        }

        processingService.process(eventId, eventType, paymentId);
    }
}