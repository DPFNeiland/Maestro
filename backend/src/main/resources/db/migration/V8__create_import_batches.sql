CREATE TABLE import_batches (
    batch_id VARCHAR(36) PRIMARY KEY,
    company_id VARCHAR(64) NOT NULL,
    created_by_user_id VARCHAR(64) NOT NULL,
    source_file_name VARCHAR(255) NOT NULL,
    source_sha256 VARCHAR(64) NOT NULL,
    status VARCHAR(24) NOT NULL,
    total_rows INTEGER NOT NULL,
    valid_rows INTEGER NOT NULL,
    invalid_rows INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL,
    confirmed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    CONSTRAINT fk_import_batches_company
        FOREIGN KEY (company_id) REFERENCES companies (company_id),
    CONSTRAINT fk_import_batches_user
        FOREIGN KEY (created_by_user_id) REFERENCES auth_users (user_id),
    CONSTRAINT ck_import_batches_status CHECK (
        status IN ('PRONTO', 'COM_ERROS', 'CONFIRMADO', 'CANCELADO')
    ),
    CONSTRAINT ck_import_batches_totals CHECK (
        total_rows >= 0 AND valid_rows >= 0 AND invalid_rows >= 0
        AND total_rows = valid_rows + invalid_rows
    ),
    CONSTRAINT ck_import_batches_dates CHECK (
        (status = 'CONFIRMADO' AND confirmed_at IS NOT NULL AND cancelled_at IS NULL)
        OR (status = 'CANCELADO' AND cancelled_at IS NOT NULL AND confirmed_at IS NULL)
        OR (status IN ('PRONTO', 'COM_ERROS') AND confirmed_at IS NULL AND cancelled_at IS NULL)
    )
);

CREATE TABLE import_batch_rows (
    batch_id VARCHAR(36) NOT NULL,
    row_number INTEGER NOT NULL,
    valid BOOLEAN NOT NULL,
    error_message VARCHAR(500),
    usage_id VARCHAR(64),
    occurred_at TIMESTAMP,
    employee_id VARCHAR(64),
    company_id VARCHAR(64),
    department_id VARCHAR(64),
    ai_tool_id VARCHAR(64),
    model_id VARCHAR(64),
    application VARCHAR(150),
    request_count INTEGER,
    input_tokens BIGINT,
    output_tokens BIGINT,
    latency_ms NUMERIC(12, 3),
    request_status VARCHAR(50),
    project_id VARCHAR(64),
    cost_center VARCHAR(100),
    PRIMARY KEY (batch_id, row_number),
    CONSTRAINT fk_import_batch_rows_batch
        FOREIGN KEY (batch_id) REFERENCES import_batches (batch_id) ON DELETE CASCADE,
    CONSTRAINT ck_import_batch_rows_number CHECK (row_number > 1),
    CONSTRAINT ck_import_batch_rows_error CHECK (
        (valid = TRUE AND error_message IS NULL)
        OR (valid = FALSE AND error_message IS NOT NULL)
    )
);

CREATE INDEX idx_import_batches_company_created
    ON import_batches (company_id, created_at DESC, batch_id);
