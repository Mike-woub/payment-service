package com.payment.processing.payment.event;

import java.math.BigDecimal;

public record PaymentCreatedEvent(
        Integer schemaVersion,
        String eventType,
        String paymentId,
        String customerId,
        String orderId,
        BigDecimal amount,
        String currency,
        String paymentMethod
) {}