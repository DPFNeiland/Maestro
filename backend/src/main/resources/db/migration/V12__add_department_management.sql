ALTER TABLE departments ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE departments ADD COLUMN manager_user_id VARCHAR(64);

ALTER TABLE auth_users ADD CONSTRAINT uk_auth_users_tenant_id UNIQUE (company_id, user_id);

ALTER TABLE departments ADD CONSTRAINT fk_departments_manager
    FOREIGN KEY (company_id, manager_user_id)
    REFERENCES auth_users (company_id, user_id);

CREATE INDEX idx_departments_company_active ON departments (company_id, active);
CREATE INDEX idx_departments_manager ON departments (manager_user_id);
