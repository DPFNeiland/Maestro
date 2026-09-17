ALTER TABLE import_batches
    ADD COLUMN file_type VARCHAR(40) NOT NULL DEFAULT 'AI_USAGE_LOGS';

ALTER TABLE import_batches
    ADD COLUMN schema_version VARCHAR(16) NOT NULL DEFAULT 'v1';

ALTER TABLE import_batches
    ADD CONSTRAINT ck_import_batches_file_type CHECK (file_type IN (
        'COMPANIES', 'DEPARTMENTS', 'EMPLOYEES', 'AI_TOOLS', 'AI_MODELS',
        'AI_USAGE_LOGS', 'AI_BILLING', 'AI_BUDGETS', 'AI_LICENSES',
        'TRAINING_RECORDS', 'APPROVED_AI_TOOLS', 'SECURITY_EVENTS', 'PROJECTS',
        'PULL_REQUESTS', 'ISSUES', 'BUILDS', 'DEPLOYMENTS'
    ));

ALTER TABLE import_batches
    ADD CONSTRAINT ck_import_batches_schema_version CHECK (schema_version = 'v1');

ALTER TABLE import_batch_rows
    ADD COLUMN record_data TEXT;
