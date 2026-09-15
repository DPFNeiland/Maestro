package org.espm.validarlgpd.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RiskDecisionRequest(
        @NotBlank String tableName,
        @NotBlank String fieldName,
        @NotBlank @Size(max = 1000) String justification,
        @Size(max = 100) String jiraReference,
        @Size(max = 100) String adrReference,
        @NotBlank String migrationReference
) {}
