ALTER TABLE import_batches
    ADD COLUMN processing_version INTEGER NOT NULL DEFAULT 1;

ALTER TABLE import_batches
    ADD COLUMN previous_batch_id VARCHAR(36);

ALTER TABLE import_batches
    ADD COLUMN duplicate_of_batch_id VARCHAR(36);

ALTER TABLE import_batches
    DROP CONSTRAINT ck_import_batches_status;

ALTER TABLE import_batches
    ADD CONSTRAINT ck_import_batches_status CHECK (
        status IN ('PRONTO', 'COM_ERROS', 'CONFIRMADO', 'CANCELADO', 'DUPLICADO')
    );

ALTER TABLE import_batches
    DROP CONSTRAINT ck_import_batches_dates;

ALTER TABLE import_batches
    ADD CONSTRAINT ck_import_batches_dates CHECK (
        (status = 'CONFIRMADO' AND confirmed_at IS NOT NULL AND cancelled_at IS NULL)
        OR (status = 'CANCELADO' AND cancelled_at IS NOT NULL AND confirmed_at IS NULL)
        OR (status IN ('PRONTO', 'COM_ERROS', 'DUPLICADO')
            AND confirmed_at IS NULL AND cancelled_at IS NULL)
    );

ALTER TABLE import_batches
    ADD CONSTRAINT fk_import_batches_previous
        FOREIGN KEY (previous_batch_id) REFERENCES import_batches (batch_id) ON DELETE CASCADE;

ALTER TABLE import_batches
    ADD CONSTRAINT fk_import_batches_duplicate
        FOREIGN KEY (duplicate_of_batch_id) REFERENCES import_batches (batch_id) ON DELETE CASCADE;

ALTER TABLE import_batches
    ADD CONSTRAINT uk_import_batches_previous UNIQUE (previous_batch_id);

ALTER TABLE import_batches
    ADD CONSTRAINT ck_import_batches_lineage CHECK (
        processing_version >= 1
        AND (
            (status = 'DUPLICADO'
                AND duplicate_of_batch_id IS NOT NULL
                AND previous_batch_id IS NULL
                AND total_rows = 0 AND valid_rows = 0 AND invalid_rows = 0)
            OR
            (status <> 'DUPLICADO'
                AND duplicate_of_batch_id IS NULL
                AND (
                    (processing_version = 1 AND previous_batch_id IS NULL)
                    OR (processing_version > 1 AND previous_batch_id IS NOT NULL)
                ))
        )
    );

CREATE INDEX idx_import_batches_lineage
    ON import_batches (company_id, previous_batch_id, processing_version);

CREATE TABLE import_file_idempotency (
    company_id VARCHAR(64) NOT NULL,
    file_type VARCHAR(40) NOT NULL,
    schema_version VARCHAR(16) NOT NULL,
    source_sha256 VARCHAR(64) NOT NULL,
    canonical_batch_id VARCHAR(36) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (company_id, file_type, schema_version, source_sha256),
    CONSTRAINT uk_import_file_idempotency_batch UNIQUE (canonical_batch_id),
    CONSTRAINT fk_import_file_idempotency_company
        FOREIGN KEY (company_id) REFERENCES companies (company_id),
    CONSTRAINT fk_import_file_idempotency_batch
        FOREIGN KEY (canonical_batch_id) REFERENCES import_batches (batch_id) ON DELETE CASCADE
);

INSERT INTO import_file_idempotency (
    company_id, file_type, schema_version, source_sha256, canonical_batch_id, created_at
)
SELECT company_id, file_type, schema_version, source_sha256, batch_id, created_at
FROM (
    SELECT lote.*,
           ROW_NUMBER() OVER (
               PARTITION BY company_id, file_type, schema_version, source_sha256
               ORDER BY created_at, batch_id
           ) AS ordem_idempotencia
    FROM import_batches lote
) lotes_ordenados
WHERE ordem_idempotencia = 1;
