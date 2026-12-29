package com.payment.processing.payment.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "payment_processing_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payment_processing_event_id",
                        columnNames = "event_id"
                )
        }
)
@Getter
@NoArgsConstructor
public class PaymentProcessingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "event_id", nullable = false, unique = true)
    private UUID eventId;

    @Column(name = "payment_id", nullable = false)
    private UUID paymentId;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public static PaymentProcessingRecord create(
            UUID eventId,
            UUID paymentId
    ) {
        PaymentProcessingRecord record = new PaymentProcessingRecord();
        record.eventId = eventId;
        record.paymentId = paymentId;
        record.status = "SIMULATED_SUCCESS";
        record.processedAt = Instant.now();

        return record;
    }
}