package org.espm.validarlgpd.domain;

import jakarta.validation.constraints.NotBlank;

public record PersonalDataRecord(
        @NotBlank String tableName,
        @NotBlank String fieldName,
        String riskOwner,
        String riskJustification,
        String jiraReference,
        String adrReference,
        boolean requestRiskAcceptance
) {}
