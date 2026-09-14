package org.espm.indicecoberturakpi.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record KpiCoverageResult(
        String tenantId,
        String kpiName,
        String period,
        String unit,
        BigDecimal indicatorValue,
        BigDecimal coveragePercentage,
        String confidenceTier,
        CoverageStatus status,
        boolean conclusive,
        int expectedCount,
        Integer observedCount,
        LocalDate lastUpdateDate,
        LocalDate referenceDate,
        String source,
        String calculationRule,
        String ruleBands) {
}
