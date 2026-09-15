package org.espm.indicecoberturakpi.domain;

import java.math.BigDecimal;
import java.time.Duration;

public record KpiDefinition(
        String name,
        String unit,
        Integer expectedCount,
        ExpectedCountMode expectedCountMode,
        String source,
        Duration updateWindow,
        BigDecimal highThreshold,
        BigDecimal mediumThreshold,
        BigDecimal lowThreshold) {
}
