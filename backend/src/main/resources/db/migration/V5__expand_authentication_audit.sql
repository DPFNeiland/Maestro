ALTER TABLE authentication_login_events ADD COLUMN company_id VARCHAR(64);
ALTER TABLE authentication_login_events ADD COLUMN event_type VARCHAR(32) NOT NULL DEFAULT 'LOGIN';
ALTER TABLE authentication_login_events ADD COLUMN origin VARCHAR(128) NOT NULL DEFAULT 'unknown';
ALTER TABLE authentication_login_events ALTER COLUMN email_normalized DROP NOT NULL;

UPDATE authentication_login_events evento
SET company_id = (
    SELECT usuario.company_id
    FROM auth_users usuario
    WHERE usuario.user_id = evento.user_id
)
WHERE evento.user_id IS NOT NULL;

ALTER TABLE authentication_login_events DROP CONSTRAINT ck_login_events_result;
ALTER TABLE authentication_login_events ADD CONSTRAINT ck_auth_events_result
    CHECK (result IN ('SUCCESS', 'FAILURE', 'BLOCKED', 'REVOKED'));
ALTER TABLE authentication_login_events ADD CONSTRAINT ck_auth_events_type
    CHECK (event_type IN ('LOGIN', 'REFRESH', 'LOGOUT', 'REVOCATION'));
ALTER TABLE authentication_login_events ADD CONSTRAINT fk_auth_events_company
    FOREIGN KEY (company_id) REFERENCES companies (company_id) ON DELETE SET NULL;

CREATE INDEX idx_auth_events_tenant_time
    ON authentication_login_events (company_id, occurred_at);
CREATE INDEX idx_auth_events_type_time
    ON authentication_login_events (event_type, occurred_at);
