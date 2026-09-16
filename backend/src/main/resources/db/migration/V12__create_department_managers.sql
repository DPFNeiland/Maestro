ALTER TABLE auth_users DROP CONSTRAINT ck_auth_users_role;
ALTER TABLE auth_users DROP CONSTRAINT ck_auth_users_scope;

ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_role
    CHECK (access_role IN ('PLATFORM_ADMIN', 'TENANT_USER', 'MANAGER'));
ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_scope
    CHECK ((access_role = 'PLATFORM_ADMIN' AND company_id IS NULL)
        OR (access_role IN ('TENANT_USER', 'MANAGER') AND company_id IS NOT NULL));

ALTER TABLE authentication_login_events DROP CONSTRAINT ck_auth_events_result;
ALTER TABLE authentication_login_events DROP CONSTRAINT ck_auth_events_type;
ALTER TABLE authentication_login_events ADD CONSTRAINT ck_auth_events_result
    CHECK (result IN ('SUCCESS', 'FAILURE', 'BLOCKED', 'REVOKED', 'DENIED'));
ALTER TABLE authentication_login_events ADD CONSTRAINT ck_auth_events_type
    CHECK (event_type IN ('LOGIN', 'REFRESH', 'LOGOUT', 'REVOCATION', 'AUTHORIZATION'));

CREATE TABLE department_managers (
    manager_id VARCHAR(64) PRIMARY KEY,
    company_id VARCHAR(64) NOT NULL,
    department_id VARCHAR(64) NOT NULL,
    CONSTRAINT fk_department_managers_employee
        FOREIGN KEY (company_id, manager_id) REFERENCES employees (company_id, employee_id),
    CONSTRAINT fk_department_managers_department
        FOREIGN KEY (company_id, department_id) REFERENCES departments (company_id, department_id),
    CONSTRAINT uk_department_managers_scope
        UNIQUE (company_id, department_id, manager_id)
);

CREATE TABLE department_primary_managers (
    company_id VARCHAR(64) NOT NULL,
    department_id VARCHAR(64) NOT NULL,
    manager_id VARCHAR(64) NOT NULL,
    CONSTRAINT pk_department_primary_managers
        PRIMARY KEY (company_id, department_id),
    CONSTRAINT uk_department_primary_manager
        UNIQUE (manager_id),
    CONSTRAINT fk_department_primary_manager_membership
        FOREIGN KEY (company_id, department_id, manager_id)
        REFERENCES department_managers (company_id, department_id, manager_id)
);

CREATE INDEX idx_department_managers_department
    ON department_managers (company_id, department_id, manager_id);
