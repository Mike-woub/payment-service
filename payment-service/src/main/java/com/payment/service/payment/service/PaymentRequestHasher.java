package com.payment.service.payment.service;

import com.payment.service.payment.dto.PaymentRequest;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

@Component
public class PaymentRequestHasher {

    public String hash(PaymentRequest request) {
        Objects.requireNonNull(request, "Payment request is required");

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            update(digest, request.getCustomerId().toString());
            update(digest, request.getOrderId().toString());
            update(digest, request.getAmount()
                    .stripTrailingZeros()
                    .toPlainString());
            update(digest, request.getCurrency());
            update(digest, request.getPaymentMethod());

            return HexFormat.of().formatHex(digest.digest());

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private void update(MessageDigest digest, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);

        // Prefix each value with its byte length to avoid ambiguous concatenation.
        digest.update(ByteBuffer.allocate(Integer.BYTES)
                .putInt(bytes.length)
                .array());

        digest.update(bytes);
    }
}