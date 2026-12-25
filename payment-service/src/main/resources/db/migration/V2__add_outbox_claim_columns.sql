ALTER TABLE outbox_events
    ADD COLUMN locked_until TIMESTAMPTZ,
    ADD COLUMN claim_token UUID;