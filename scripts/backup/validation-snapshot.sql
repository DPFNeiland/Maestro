WITH relationship_checks AS (
    SELECT
        (SELECT COUNT(*)
         FROM auth_users u
         LEFT JOIN companies c ON c.company_id = u.company_id
         LEFT JOIN employees e ON e.company_id = u.company_id AND e.employee_id = u.user_id
         WHERE u.company_id IS NOT NULL AND (c.company_id IS NULL OR e.employee_id IS NULL))
            AS tenant_users_without_company_employee,
        (SELECT COUNT(*)
         FROM ai_usage_logs l
         LEFT JOIN companies c ON c.company_id = l.company_id
         LEFT JOIN employees e ON e.company_id = l.company_id AND e.employee_id = l.employee_id
         LEFT JOIN departments d ON d.company_id = l.company_id AND d.department_id = l.department_id
         LEFT JOIN ai_models m ON m.ai_tool_id = l.ai_tool_id AND m.model_id = l.model_id
         LEFT JOIN projects p ON p.company_id = l.company_id AND p.project_id = l.project_id
         WHERE c.company_id IS NULL OR e.employee_id IS NULL OR d.department_id IS NULL
            OR m.model_id IS NULL OR (l.project_id IS NOT NULL AND p.project_id IS NULL))
            AS usage_relationship_violations,
        (SELECT COUNT(*)
         FROM builds b
         LEFT JOIN projects p ON p.company_id = b.company_id AND p.project_id = b.project_id
         WHERE p.project_id IS NULL) AS build_relationship_violations
), totals AS (
    SELECT
        (SELECT COUNT(*) FROM companies) AS companies,
        (SELECT COUNT(*) FROM auth_users) AS users,
        (SELECT COUNT(*) FROM ai_usage_logs) AS usage_records,
        (SELECT COUNT(*) FROM builds) AS build_records,
        (SELECT COALESCE(SUM(request_count), 0) FROM ai_usage_logs) AS total_requests,
        (SELECT COALESCE(SUM(input_tokens), 0) FROM ai_usage_logs) AS total_input_tokens,
        (SELECT COALESCE(SUM(output_tokens), 0) FROM ai_usage_logs) AS total_output_tokens,
        (SELECT COUNT(*) FROM builds WHERE status = 'success') AS successful_builds
)
SELECT jsonb_build_object(
    'companies', totals.companies,
    'users', totals.users,
    'usageRecords', totals.usage_records,
    'buildRecords', totals.build_records,
    'indicators', jsonb_build_object(
        'totalRequests', totals.total_requests,
        'totalInputTokens', totals.total_input_tokens,
        'totalOutputTokens', totals.total_output_tokens,
        'successfulBuilds', totals.successful_builds
    ),
    'relationships', jsonb_build_object(
        'tenantUsersWithoutCompanyEmployee', checks.tenant_users_without_company_employee,
        'usageRelationshipViolations', checks.usage_relationship_violations,
        'buildRelationshipViolations', checks.build_relationship_violations,
        'totalViolations', checks.tenant_users_without_company_employee
            + checks.usage_relationship_violations
            + checks.build_relationship_violations
    )
)::text
FROM totals
CROSS JOIN relationship_checks checks;
