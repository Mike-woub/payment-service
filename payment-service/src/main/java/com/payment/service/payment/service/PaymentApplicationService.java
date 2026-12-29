package com.payment.service.payment.service;

import com.payment.service.outbox.domain.EventType;
import com.payment.service.outbox.domain.OutboxEvent;
import com.payment.service.outbox.repository.OutboxEventRepository;
import com.payment.service.payment.domain.Payment;
import com.payment.service.payment.dto.PaymentRequest;
import com.payment.service.payment.dto.PaymentResponse;
import com.payment.service.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentApplicationService {

    private final PaymentRepository paymentRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final PaymentRequestHasher paymentRequestHasher;
    private final ObjectMapper objectMapper;

    @Transactional
    public PaymentResponse createPayment(
            PaymentRequest paymentRequest,
            String idempotencyKey) {

        validateIdempotencyKey(idempotencyKey);

        String requestHash = paymentRequestHasher.hash(paymentRequest);

        // 1. Check whether this request has already been processed.
        var existingPayment = paymentRepository
                .findByCustomerIdAndIdempotencyKey(
                        paymentRequest.getCustomerId(),
                        idempotencyKey
                );

        if (existingPayment.isPresent()) {
            Payment existing = existingPayment.get();

            // Same key, different request: reject it.
            if (!existing.getRequestHash().equals(requestHash)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key was already used with a different request"
                );
            }

            // Same key, same request: return the original payment.
            return toResponse(existing);
        }

        // 2. Create and persist the payment.
        Payment payment = Payment.create(
                paymentRequest.getCustomerId(),
                paymentRequest.getOrderId(),
                paymentRequest.getAmount(),
                paymentRequest.getCurrency(),
                paymentRequest.getPaymentMethod(),
                idempotencyKey,
                requestHash
        );

        Payment savedPayment = paymentRepository.saveAndFlush(payment);

        // 3. Build the event payload.
        Map<String, Object> payload = Map.of(
                "schemaVersion", 1,
                "eventType", EventType.PAYMENT_CREATED.name(),
                "paymentId", savedPayment.getId().toString(),
                "customerId", savedPayment.getCustomerId().toString(),
                "orderId", savedPayment.getOrderId().toString(),
                "amount", savedPayment.getAmount(),
                "currency", savedPayment.getCurrency(),
                "paymentMethod", savedPayment.getPaymentMethod()
        );

        var jsonPayload = objectMapper.valueToTree(payload);

        // 4. Create and persist the outbox event.
        OutboxEvent event = OutboxEvent.create(
                savedPayment.getId(),
                "PAYMENT",
                EventType.PAYMENT_CREATED,
                jsonPayload
        );

        outboxEventRepository.save(event);

        // 5. Return the API response.
        return toResponse(savedPayment);
    }

    private void validateIdempotencyKey(String idempotencyKey) {
        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 128) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A non-empty Idempotency-Key of at most 128 characters is required"
            );
        }
    }

    private PaymentResponse toResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setCustomerId(payment.getCustomerId());
        response.setOrderId(payment.getOrderId());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setStatus(payment.getStatus());
        response.setCreatedAt(payment.getCreatedAt());

        return response;
    }
}