ALTER TABLE auth_users ALTER COLUMN company_id DROP NOT NULL;

ALTER TABLE auth_users ADD COLUMN access_role VARCHAR(32) NOT NULL DEFAULT 'TENANT_USER';
ALTER TABLE auth_users ADD COLUMN failed_login_attempts INTEGER NOT NULL DEFAULT 0;
ALTER TABLE auth_users ADD COLUMN failure_window_started_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE auth_users ADD COLUMN locked_until TIMESTAMP WITH TIME ZONE;

ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_role
    CHECK (access_role IN ('PLATFORM_ADMIN', 'TENANT_USER'));
ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_scope
    CHECK ((access_role = 'PLATFORM_ADMIN' AND company_id IS NULL)
        OR (access_role = 'TENANT_USER' AND company_id IS NOT NULL));
ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_failed_attempts
    CHECK (failed_login_attempts >= 0);

CREATE TABLE authentication_login_events (
    login_event_id UUID PRIMARY KEY,
    user_id VARCHAR(64),
    email_normalized VARCHAR(320) NOT NULL,
    result VARCHAR(16) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_login_events_user
        FOREIGN KEY (user_id) REFERENCES auth_users (user_id) ON DELETE SET NULL,
    CONSTRAINT ck_login_events_result
        CHECK (result IN ('SUCCESS', 'FAILURE', 'BLOCKED'))
);

CREATE INDEX idx_login_events_email_time
    ON authentication_login_events (email_normalized, occurred_at);
