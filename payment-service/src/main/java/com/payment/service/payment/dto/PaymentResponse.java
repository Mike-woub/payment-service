package com.payment.service.payment.dto;

import com.payment.service.payment.domain.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
public class PaymentResponse {
    private UUID paymentId;
    private UUID customerId;
    private UUID orderId;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private PaymentStatus status;
    private Instant createdAt;
}
