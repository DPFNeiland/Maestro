package org.espm.validarlgpd.domain;

import java.util.List;

public record LgpdChecklistResult(
        boolean compliant,
        List<String> violations,
        List<String> pendingRisks,
        int totalFieldsAnalyzed
) {}