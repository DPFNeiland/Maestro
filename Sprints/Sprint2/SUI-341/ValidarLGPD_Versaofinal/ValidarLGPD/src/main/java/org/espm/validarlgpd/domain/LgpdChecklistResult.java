package org.espm.validarlgpd.domain;

import java.util.List;

public record LgpdChecklistResult(
        ComplianceStatus status,
        boolean compliant,
        String inventoryVersion,
        String inventorySha256,
        String schemaSha256,
        List<String> violations,
        List<String> pendingRisks,
        List<String> conformities,
        int totalFieldsAnalyzed
) {}
