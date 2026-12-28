package com.payment.service.outbox.service;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class OutboxRetryPolicy {
    private static final long BASE_DELAY_SECONDS = 2;
    private static final long MAX_DELAY_SECONDS = 300;

    public Duration calculateDelay (int attempts){
        if (attempts < 1){
            throw new IllegalArgumentException("Attempts must be at least 1");
        }

        long exponentialDelay = BASE_DELAY_SECONDS *(1L << (attempts -1 ));
        long delay =  Math.min(exponentialDelay, MAX_DELAY_SECONDS);


        return Duration.ofSeconds(delay);
    }
}
