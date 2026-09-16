ALTER TABLE auth_users ADD COLUMN full_name VARCHAR(200);

UPDATE auth_users
SET full_name = CASE
    WHEN company_id IS NULL THEN 'Administrador global'
    ELSE user_id
END;

ALTER TABLE auth_users ALTER COLUMN full_name SET NOT NULL;
ALTER TABLE auth_users ALTER COLUMN full_name SET DEFAULT '';

ALTER TABLE auth_users DROP CONSTRAINT ck_auth_users_role;
ALTER TABLE auth_users DROP CONSTRAINT ck_auth_users_scope;

ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_role
    CHECK (access_role IN (
        'PLATFORM_ADMIN', 'TENANT_ADMIN', 'MANAGER', 'COLLABORATOR', 'TENANT_USER'
    ));

ALTER TABLE auth_users ADD CONSTRAINT ck_auth_users_scope
    CHECK ((access_role = 'PLATFORM_ADMIN' AND company_id IS NULL)
        OR (access_role <> 'PLATFORM_ADMIN' AND company_id IS NOT NULL));
