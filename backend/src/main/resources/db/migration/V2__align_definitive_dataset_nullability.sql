ALTER TABLE employees
    ALTER COLUMN cost_center DROP NOT NULL;

ALTER TABLE ai_usage_logs
    ALTER COLUMN latency_ms DROP NOT NULL;

ALTER TABLE ai_usage_logs
    ALTER COLUMN cost_center DROP NOT NULL;

ALTER TABLE pull_requests
    ALTER COLUMN review_count DROP NOT NULL;
