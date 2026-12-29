package com.payment.processing.payment.repository;

import com.payment.processing.payment.domain.PaymentProcessingRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentProcessingRecordRepository
        extends JpaRepository<PaymentProcessingRecord, UUID> {
}