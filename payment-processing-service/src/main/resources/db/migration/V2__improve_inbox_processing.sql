ALTER TABLE inbox_events
DROP CONSTRAINT chk_inbox_status;

ALTER TABLE inbox_events
    ADD CONSTRAINT chk_inbox_status
        CHECK (status IN ('RECEIVED', 'PROCESSING', 'PROCESSED', 'FAILED'));

ALTER TABLE inbox_events
    ADD COLUMN attempts INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN locked_until TIMESTAMPTZ,
    ADD COLUMN claim_token UUID,
    ADD COLUMN last_error TEXT;