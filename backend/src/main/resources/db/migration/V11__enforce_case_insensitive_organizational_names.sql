ALTER TABLE departments ADD COLUMN department_name_normalized VARCHAR(600);

UPDATE departments
SET department_name_normalized = LOWER(BTRIM(department_name,
    U&'\0009\000A\000B\000C\000D\001C\001D\001E\001F\0020\1680\2000\2001\2002\2003\2004\2005\2006\2008\2009\200A\2028\2029\205F\3000')
    ${name_casefold_collation});

ALTER TABLE departments ALTER COLUMN department_name_normalized SET NOT NULL;

ALTER TABLE departments ADD CONSTRAINT ck_departments_name_normalized
    CHECK (department_name_normalized = LOWER(BTRIM(department_name,
        U&'\0009\000A\000B\000C\000D\001C\001D\001E\001F\0020\1680\2000\2001\2002\2003\2004\2005\2006\2008\2009\200A\2028\2029\205F\3000')
        ${name_casefold_collation}));

ALTER TABLE departments ADD CONSTRAINT uk_departments_company_name_normalized
    UNIQUE (company_id, department_name_normalized);

ALTER TABLE job_roles ADD COLUMN job_role_name_normalized VARCHAR(600);

UPDATE job_roles
SET job_role_name_normalized = LOWER(BTRIM(job_role_name,
    U&'\0009\000A\000B\000C\000D\001C\001D\001E\001F\0020\1680\2000\2001\2002\2003\2004\2005\2006\2008\2009\200A\2028\2029\205F\3000')
    ${name_casefold_collation});

ALTER TABLE job_roles ALTER COLUMN job_role_name_normalized SET NOT NULL;

ALTER TABLE job_roles ADD CONSTRAINT ck_job_roles_name_normalized
    CHECK (job_role_name_normalized = LOWER(BTRIM(job_role_name,
        U&'\0009\000A\000B\000C\000D\001C\001D\001E\001F\0020\1680\2000\2001\2002\2003\2004\2005\2006\2008\2009\200A\2028\2029\205F\3000')
        ${name_casefold_collation}));

ALTER TABLE job_roles ADD CONSTRAINT uk_job_roles_company_name_normalized
    UNIQUE (company_id, job_role_name_normalized);
