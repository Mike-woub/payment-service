package com.payment.service.payment.repository;

import com.payment.service.payment.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByCustomerIdAndIdempotencyKey(
            UUID customerId,
            String idempotencyKey
    );
}
