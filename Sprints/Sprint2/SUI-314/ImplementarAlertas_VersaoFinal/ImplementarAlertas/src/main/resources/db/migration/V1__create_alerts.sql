CREATE TABLE alerts (
    alert_id UUID NOT NULL,
    tenant_id VARCHAR(100) NOT NULL,
    period VARCHAR(20) NOT NULL,
    category VARCHAR(30) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    cause VARCHAR(255) NOT NULL,
    recommended_action VARCHAR(500) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    source_reference VARCHAR(150) NOT NULL,
    evidence VARCHAR(4000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    resolved_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(20) NOT NULL,
    deduplication_key VARCHAR(400) NOT NULL,
    CONSTRAINT pk_alerts PRIMARY KEY (alert_id),
    CONSTRAINT uk_alert_deduplication_key UNIQUE (deduplication_key)
);

CREATE INDEX idx_alerts_tenant_created_at
    ON alerts (tenant_id, created_at DESC);

CREATE INDEX idx_alerts_tenant_period_created_at
    ON alerts (tenant_id, period, created_at DESC);
