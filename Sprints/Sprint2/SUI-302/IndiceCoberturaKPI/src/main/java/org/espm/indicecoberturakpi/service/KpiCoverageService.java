package org.espm.indicecoberturakpi.service;

import org.espm.indicecoberturakpi.domain.KpiInput;
import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class KpiCoverageService {

    private static final BigDecimal THRESHOLD_CONCLUSIVE = new BigDecimal("70.00");

    public KpiCoverageResult evaluateCoverage(KpiInput input) {
        // Distingue dado ausente de valor zero válido
        if (input.sourceDataMissing() || input.expectedCount() <= 0) {
            return new KpiCoverageResult(
                    input.kpiName(),
                    input.period(),
                    BigDecimal.ZERO,
                    "INSUFFICIENT",
                    false,
                    input.expectedCount(),
                    input.observedCount(),
                    input.lastUpdateDate(),
                    "Coverage = (Observed / Expected) * 100. Dado ausente explicitamente sinalizado.",
                    true
            );
        }

        BigDecimal observed = new BigDecimal(input.observedCount());
        BigDecimal expected = new BigDecimal(input.expectedCount());

        BigDecimal coverage = observed
                .divide(expected, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100.00"));

        String tier;
        if (coverage.compareTo(new BigDecimal("90.00")) >= 0) {
            tier = "HIGH";
        } else if (coverage.compareTo(new BigDecimal("70.00")) >= 0) {
            tier = "MEDIUM";
        } else if (coverage.compareTo(new BigDecimal("50.00")) >= 0) {
            tier = "LOW";
        } else {
            tier = "INSUFFICIENT";
        }

        boolean isConclusive = coverage.compareTo(THRESHOLD_CONCLUSIVE) >= 0;

        return new KpiCoverageResult(
                input.kpiName(),
                input.period(),
                coverage,
                tier,
                isConclusive,
                input.expectedCount(),
                input.observedCount(),
                input.lastUpdateDate(),
                "Coverage = (Observed / Expected) * 100",
                false
        );
    }
}