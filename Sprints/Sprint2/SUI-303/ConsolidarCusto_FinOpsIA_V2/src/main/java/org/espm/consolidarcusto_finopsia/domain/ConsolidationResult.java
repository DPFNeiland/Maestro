package org.espm.consolidarcusto_finopsia.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ConsolidationResult(
        Map<FinOpsGroupingKey, BigDecimal> consolidatedCosts,
        BigDecimal totalReconciledAmount,
        boolean isReconciled, // Comparado contra um total independente
        List<String> missingSources, // Fontes que retornaram ausência e não zero
        List<String> auditLogs
) {}