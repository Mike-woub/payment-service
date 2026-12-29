CREATE TABLE payment_processing_records (
                                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                            event_id UUID NOT NULL,
                                            payment_id UUID NOT NULL,
                                            status VARCHAR(30) NOT NULL,
                                            processed_at TIMESTAMPTZ NOT NULL,

                                            CONSTRAINT uk_payment_processing_event_id UNIQUE (event_id)
);