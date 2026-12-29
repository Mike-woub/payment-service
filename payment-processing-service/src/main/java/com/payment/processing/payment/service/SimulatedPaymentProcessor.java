package com.payment.processing.payment.service;

import com.payment.processing.payment.domain.PaymentProcessingRecord;
import com.payment.processing.payment.repository.PaymentProcessingRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SimulatedPaymentProcessor {

    private final PaymentProcessingRecordRepository repository;

    public void process(UUID eventId, UUID paymentId) {

        System.out.println(
                "Simulating payment processing for: " + paymentId
        );

        PaymentProcessingRecord record =
                PaymentProcessingRecord.create(eventId, paymentId);

        repository.save(record);
    }
}