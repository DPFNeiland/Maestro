package org.espm.consolidarcusto_finopsia.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ConsolidationResult(
        Map<FinOpsGroupingKey, BigDecimal> consolidatedCosts,
        BigDecimal calculatedTotalAmount,
        BigDecimal independentExpectedTotal,
        boolean isReconciled,
        ConsolidationStatus status,
        List<String> missingSources,
        List<String> rejectedParcels,
        List<String> auditLogs,
        Map<String, ExchangeRate> exchangeRates
) {}
