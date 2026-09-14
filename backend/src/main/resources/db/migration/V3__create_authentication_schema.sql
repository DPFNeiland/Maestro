CREATE TABLE auth_users (
    user_id VARCHAR(64) PRIMARY KEY,
    company_id VARCHAR(64) NOT NULL,
    email_normalized VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL,
    CONSTRAINT fk_auth_users_employee
        FOREIGN KEY (company_id, user_id)
        REFERENCES employees (company_id, employee_id),
    CONSTRAINT uk_auth_users_email UNIQUE (email_normalized),
    CONSTRAINT ck_auth_users_email_normalized
        CHECK (email_normalized = LOWER(email_normalized))
);

CREATE TABLE refresh_tokens (
    refresh_token_id UUID PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id) REFERENCES auth_users (user_id),
    CONSTRAINT uk_refresh_tokens_hash UNIQUE (token_hash),
    CONSTRAINT ck_refresh_tokens_expiration CHECK (expires_at > created_at),
    CONSTRAINT ck_refresh_tokens_revocation
        CHECK (revoked_at IS NULL OR revoked_at >= created_at)
);

CREATE INDEX idx_refresh_tokens_user ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_expiration ON refresh_tokens (expires_at);
