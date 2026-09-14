package org.espm.indicecoberturakpi.domain;

import java.time.LocalDate;

public record KpiInput(
        String kpiName,
        String period,
        int expectedCount,
        int observedCount,
        LocalDate lastUpdateDate,
        boolean sourceDataMissing
) {}