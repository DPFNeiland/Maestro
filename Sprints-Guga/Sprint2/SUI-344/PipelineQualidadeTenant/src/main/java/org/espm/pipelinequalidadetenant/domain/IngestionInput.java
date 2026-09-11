package org.espm.pipelinequalidadetenant.domain;

import java.util.List;

public record IngestionInput(
        String recordId,
        String tenantId,
        String authenticatedTenantId,
        boolean foreignKeyExists,
        boolean missingRequiredField,
        String textValue,
        List<String> allowedDepartments,
        Double numericValue,
        boolean isZeroValue
) {}