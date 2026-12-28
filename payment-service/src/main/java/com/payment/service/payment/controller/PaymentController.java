package com.payment.service.payment.controller;

import com.payment.service.payment.dto.PaymentRequest;
import com.payment.service.payment.dto.PaymentResponse;
import com.payment.service.payment.service.PaymentApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentApplicationService paymentApplicationService;
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest paymentRequest, @RequestHeader("Idempotency-Key") String idempotencyKey){
        PaymentResponse response =paymentApplicationService.createPayment(paymentRequest,idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }
}
