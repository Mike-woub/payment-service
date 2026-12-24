
-- =====================================================
-- V1: Payment Service initial database schema
-- =====================================================

-- 1. Payments
CREATE TABLE payments (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                          customer_id UUID NOT NULL,
                          order_id UUID NOT NULL,

                          amount NUMERIC(19, 2) NOT NULL,
                          currency VARCHAR(3) NOT NULL,
                          payment_method VARCHAR(30) NOT NULL,

                          status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                          idempotency_key VARCHAR(128) NOT NULL,
                          request_hash VARCHAR(128) NOT NULL,

                          created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

                          version BIGINT NOT NULL DEFAULT 0,

    -- Business constraints
                          CONSTRAINT chk_payment_amount
                              CHECK (amount > 0),

                          CONSTRAINT chk_payment_currency
                              CHECK (currency ~ '^[A-Z]{3}$'),

    CONSTRAINT chk_payment_status
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'SUCCESS',
            'FAILED',
            'UNKNOWN'
        )),

    CONSTRAINT chk_payment_method
        CHECK (length(trim(payment_method)) > 0),

    CONSTRAINT uq_payment_idempotency
        UNIQUE (customer_id, idempotency_key)
);


-- 2. Transactional Outbox
CREATE TABLE outbox_events (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                               aggregate_id UUID NOT NULL,
                               aggregate_type VARCHAR(50) NOT NULL,

                               event_type VARCHAR(100) NOT NULL,

                               payload JSONB NOT NULL,

                               status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                               attempts INTEGER NOT NULL DEFAULT 0,

                               next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT now(),

                               created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                               published_at TIMESTAMPTZ,

                               last_error TEXT,

                               CONSTRAINT chk_outbox_status
                                   CHECK (status IN ('PENDING', 'PUBLISHED')),

                               CONSTRAINT chk_outbox_attempts
                                   CHECK (attempts >= 0),

                               CONSTRAINT chk_outbox_publication
                                   CHECK (
                                       (status = 'PENDING' AND published_at IS NULL)
                                           OR
                                       (status = 'PUBLISHED' AND published_at IS NOT NULL)
                                       )
);


-- 3. Indexes

-- Efficient idempotency lookups are already supported
-- by the unique constraint on payments.

-- Find events waiting to be published.
CREATE INDEX idx_outbox_pending_events
    ON outbox_events (next_attempt_at, created_at)
    WHERE status = 'PENDING';

-- Find events associated with a particular payment.
CREATE INDEX idx_outbox_aggregate
    ON outbox_events (aggregate_type, aggregate_id);
