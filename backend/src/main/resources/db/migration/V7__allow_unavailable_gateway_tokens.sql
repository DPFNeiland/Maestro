ALTER TABLE ai_gateway_usage_metadata DROP CONSTRAINT ck_gateway_metadata_tokens;
ALTER TABLE ai_gateway_usage_metadata ADD CONSTRAINT ck_gateway_metadata_tokens CHECK (
    (input_tokens IS NULL OR input_tokens >= 0)
    AND (output_tokens IS NULL OR output_tokens >= 0)
);

ALTER TABLE ai_gateway_usage_metadata DROP CONSTRAINT ck_gateway_metadata_completed;
ALTER TABLE ai_gateway_usage_metadata ADD CONSTRAINT ck_gateway_metadata_completed CHECK (
    status <> 'CONCLUIDA' OR latency_ms IS NOT NULL
);
