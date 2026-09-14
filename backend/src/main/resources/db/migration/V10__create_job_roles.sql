CREATE TABLE job_roles (
    job_role_id VARCHAR(64) PRIMARY KEY,
    company_id VARCHAR(64) NOT NULL,
    job_role_name VARCHAR(150) NOT NULL,
    CONSTRAINT fk_job_roles_company
        FOREIGN KEY (company_id) REFERENCES companies (company_id),
    CONSTRAINT uk_job_roles_tenant_id UNIQUE (company_id, job_role_id),
    CONSTRAINT uk_job_roles_company_name UNIQUE (company_id, job_role_name)
);

ALTER TABLE employees ADD COLUMN job_role_id VARCHAR(64);

ALTER TABLE employees ADD CONSTRAINT fk_employees_job_role
    FOREIGN KEY (company_id, job_role_id)
    REFERENCES job_roles (company_id, job_role_id);

CREATE INDEX idx_job_roles_company ON job_roles (company_id);
