package org.espm.validarlgpd.domain;

public record PersonalDataRecord(
        String fieldName,
        String category,
        String purpose,
        boolean necessityJustified,
        String retentionPolicy,
        boolean exposedInLogs,
        boolean exposedInExports,
        boolean hasUndocumentedPurpose,
        String riskOwner,
        boolean riskAccepted
) {}