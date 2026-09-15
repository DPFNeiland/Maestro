package org.espm.indicecoberturakpi.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record KpiCoverageResult(
        String tenantId,
        String kpiName,
        String period,
        String unit,
        BigDecimal indicatorValue,
        BigDecimal coveragePercentage,
        String coverageTier,
        CoverageStatus status,
        boolean conclusive,
        int expectedCount,
        Integer observedCount,
        Instant lastUpdateDate,
        Instant referenceDate,
        String source,
        String calculationRule,
        String ruleBands) {
}
