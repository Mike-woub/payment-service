CREATE TABLE inbox_events (
                              event_id UUID PRIMARY KEY,
                              event_type VARCHAR(100) NOT NULL,
                              aggregate_id UUID NOT NULL,
                              status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
                              received_at TIMESTAMPTZ NOT NULL DEFAULT now(),
                              processed_at TIMESTAMPTZ,

                              CONSTRAINT chk_inbox_status
                                  CHECK (status IN ('RECEIVED', 'PROCESSED', 'FAILED'))
);

CREATE INDEX idx_inbox_events_aggregate
    ON inbox_events(aggregate_id);