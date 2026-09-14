package org.espm.indicecoberturakpi.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record KpiCoverageResult(
        String kpiName,
        String period,
        BigDecimal coveragePercentage,
        String confidenceTier, // HIGH, MEDIUM, LOW, INSUFFICIENT
        boolean isConclusive,
        int expectedCount,
        int observedCount,
        LocalDate lastUpdateDate,
        String calculationRule,
        boolean sourceDataMissing
) {}