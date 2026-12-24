
package com.payment.service.payment.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "order_id", nullable = false)
    private UUID orderId;

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @Column(name = "payment_method", length = 30, nullable = false)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    private PaymentStatus status;

    @Column(name = "idempotency_key", length = 128, nullable = false)
    private String idempotencyKey;

    @Column(name = "request_hash", length = 128, nullable = false)
    private String requestHash;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public static Payment create(
            UUID customerId,
            UUID orderId,
            BigDecimal amount,
            String currency,
            String paymentMethod,
            String idempotencyKey,
            String requestHash
    ) {
        Objects.requireNonNull(customerId, "Customer ID is required");
        Objects.requireNonNull(orderId, "Order ID is required");
        Objects.requireNonNull(amount, "Amount is required");
        Objects.requireNonNull(currency, "Currency is required");
        Objects.requireNonNull(paymentMethod, "Payment method is required");
        Objects.requireNonNull(idempotencyKey, "Idempotency key is required");
        Objects.requireNonNull(requestHash, "Request hash is required");

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places"
            );
        }

        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Invalid currency");
        }

        if (paymentMethod.isBlank()) {
            throw new IllegalArgumentException("Payment method cannot be blank");
        }

        if (idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key cannot be blank");
        }

        if (requestHash.isBlank()) {
            throw new IllegalArgumentException("Request hash cannot be blank");
        }

        Payment payment = new Payment();

        payment.customerId = customerId;
        payment.orderId = orderId;
        payment.amount = amount;
        payment.currency = currency;
        payment.paymentMethod = paymentMethod;
        payment.idempotencyKey = idempotencyKey;
        payment.requestHash = requestHash;
        payment.status = PaymentStatus.PENDING;

        return payment;
    }

    public void markAsProcessing(){
        if (this.status == PaymentStatus.PENDING){
            this.status=PaymentStatus.PROCESSING;
            return;
        }
        throw new IllegalStateException( "Only PENDING payments can become PROCESSING");

    }
    public void markAsFailed() {
        if (this.status == PaymentStatus.FAILED) {
            return;
        }

        if (this.status == PaymentStatus.PROCESSING || this.status == PaymentStatus.UNKNOWN) {
            this.status = PaymentStatus.FAILED;
            return;
        }
        throw new IllegalStateException( "Only PROCESSING or UNKNOWN payments can become FAILED");
    }

    public void markAsSuccessful() {
        if (this.status == PaymentStatus.SUCCESS){
            return;
        }
        if (this.status == PaymentStatus.PROCESSING || this.status == PaymentStatus.UNKNOWN ) {
            this.status = PaymentStatus.SUCCESS;
            return;
        }
        throw new IllegalStateException( "Only PROCESSING or UNKNOWN payments can become SUCCESS");
    }

    public void markAsUnknown(){
        if (this.status == PaymentStatus.PROCESSING){
            this.status = PaymentStatus.UNKNOWN;
            return;
        }
        throw new IllegalStateException("Only PROCESSING payments can become UNKNOWN");
    }




}
