ALTER TABLE auth_users ADD CONSTRAINT uk_auth_users_company_user
    UNIQUE (company_id, user_id);

CREATE TABLE ai_gateway_usage_metadata (
    usage_metadata_id UUID PRIMARY KEY,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    company_id VARCHAR(64) NOT NULL,
    user_id VARCHAR(64) NOT NULL,
    provider VARCHAR(100) NOT NULL,
    model VARCHAR(150) NOT NULL,
    input_tokens BIGINT,
    output_tokens BIGINT,
    cost_usd NUMERIC(19, 8),
    latency_ms NUMERIC(19, 3),
    status VARCHAR(16) NOT NULL,
    error_type VARCHAR(64),
    error_code VARCHAR(100),
    risk_category VARCHAR(16),
    external_request_id VARCHAR(512),
    CONSTRAINT fk_gateway_metadata_tenant_user
        FOREIGN KEY (company_id, user_id) REFERENCES auth_users (company_id, user_id),
    CONSTRAINT ck_gateway_metadata_tokens CHECK (
        (input_tokens IS NULL AND output_tokens IS NULL)
        OR (input_tokens IS NOT NULL AND output_tokens IS NOT NULL
            AND input_tokens >= 0 AND output_tokens >= 0)
    ),
    CONSTRAINT ck_gateway_metadata_cost CHECK (cost_usd IS NULL OR cost_usd >= 0),
    CONSTRAINT ck_gateway_metadata_latency CHECK (latency_ms IS NULL OR latency_ms >= 0),
    CONSTRAINT ck_gateway_metadata_status CHECK (
        status IN ('CONCLUIDA', 'RECUSADA', 'INCOMPLETA', 'BLOQUEADA', 'ERRO')
    ),
    CONSTRAINT ck_gateway_metadata_risk CHECK (
        risk_category IS NULL OR risk_category IN ('BAIXO', 'MEDIO', 'ALTO', 'CRITICO')
    ),
    CONSTRAINT ck_gateway_metadata_blocked CHECK (
        status <> 'BLOQUEADA' OR risk_category IS NOT NULL
    ),
    CONSTRAINT ck_gateway_metadata_completed CHECK (
        status <> 'CONCLUIDA'
        OR (input_tokens IS NOT NULL AND output_tokens IS NOT NULL AND latency_ms IS NOT NULL)
    ),
    CONSTRAINT ck_gateway_metadata_error CHECK (
        (status = 'ERRO' AND error_type IS NOT NULL)
        OR (status <> 'ERRO' AND error_type IS NULL AND error_code IS NULL)
    )
);

CREATE INDEX idx_gateway_metadata_company_time
    ON ai_gateway_usage_metadata (company_id, occurred_at);

CREATE INDEX idx_gateway_metadata_user_time
    ON ai_gateway_usage_metadata (user_id, occurred_at);
