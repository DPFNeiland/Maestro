package org.espm.indicecoberturakpi.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record KpiInput(
        String kpiName,
        String period,
        BigDecimal indicatorValue,
        Integer observedCount,
        LocalDate lastUpdateDate,
        LocalDate referenceDate) {
}
