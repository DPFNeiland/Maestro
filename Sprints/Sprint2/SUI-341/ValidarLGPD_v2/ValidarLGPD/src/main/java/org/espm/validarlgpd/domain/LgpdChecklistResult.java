package org.espm.validarlgpd.domain;

import java.util.List;

public record LgpdChecklistResult(
        ComplianceStatus status,
        boolean compliant,
        String inventoryVersion,
        List<String> violations,
        List<String> pendingRisks,
        List<String> conformities,
        int totalFieldsAnalyzed
) {}
