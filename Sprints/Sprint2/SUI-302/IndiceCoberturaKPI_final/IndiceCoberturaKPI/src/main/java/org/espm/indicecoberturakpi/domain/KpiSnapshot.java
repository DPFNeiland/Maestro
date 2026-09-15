package org.espm.indicecoberturakpi.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KpiSnapshot(
        BigDecimal indicatorValue,
        Integer observedCount,
        Integer expectedCount,
        Instant lastUpdatedAt) {
}
