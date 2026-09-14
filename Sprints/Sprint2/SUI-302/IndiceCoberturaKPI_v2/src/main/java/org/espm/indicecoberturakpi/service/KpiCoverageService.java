package org.espm.indicecoberturakpi.service;

import org.espm.indicecoberturakpi.config.KpiCoverageProperties;
import org.espm.indicecoberturakpi.domain.CoverageStatus;
import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.espm.indicecoberturakpi.domain.KpiDefinition;
import org.espm.indicecoberturakpi.domain.KpiInput;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class KpiCoverageService {
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private final KpiCoverageProperties properties;

    public KpiCoverageService(KpiCoverageProperties properties) {
        this.properties = properties;
    }

    public KpiCoverageResult evaluateCoverage(String tenantId, KpiInput input) {
        KpiDefinition definition = properties.definitionFor(input.kpiName());
        validate(input, definition);

        LocalDate referenceDate = input.referenceDate() != null ? input.referenceDate() : LocalDate.now();
        BigDecimal coverage = input.observedCount() == null || definition.expectedCount() == 0
                ? ZERO
                : BigDecimal.valueOf(input.observedCount())
                    .divide(BigDecimal.valueOf(definition.expectedCount()), 8, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

        CoverageStatus status = determineStatus(input, definition, referenceDate, coverage);
        String tier = determineTier(coverage, status, definition);
        boolean conclusive = (status == CoverageStatus.AVAILABLE || status == CoverageStatus.PARTIAL)
                && coverage.compareTo(definition.mediumThreshold()) >= 0;

        String rule = "Coverage = (Observed / Expected) * 100; limites comparados antes do arredondamento.";
        String bands = String.format("HIGH >= %s; MEDIUM >= %s; LOW >= %s; INSUFFICIENT < %s; stale após %s",
                definition.highThreshold(), definition.mediumThreshold(), definition.lowThreshold(),
                definition.lowThreshold(), definition.updateWindow());

        return new KpiCoverageResult(
                tenantId,
                definition.name(),
                input.period(),
                definition.unit(),
                input.indicatorValue(),
                coverage.setScale(2, RoundingMode.HALF_UP),
                tier,
                status,
                conclusive,
                definition.expectedCount(),
                input.observedCount(),
                input.lastUpdateDate(),
                referenceDate,
                definition.source(),
                rule,
                bands);
    }

    private CoverageStatus determineStatus(KpiInput input, KpiDefinition definition, LocalDate referenceDate, BigDecimal coverage) {
        if (input.observedCount() == null) return CoverageStatus.MISSING;
        if (definition.expectedCount() == 0) return CoverageStatus.NOT_APPLICABLE;
        if (input.lastUpdateDate() != null && input.lastUpdateDate().plusDays(definition.updateWindow().toDays()).isBefore(referenceDate)) {
            return CoverageStatus.STALE;
        }
        return coverage.compareTo(BigDecimal.valueOf(100)) >= 0 ? CoverageStatus.AVAILABLE : CoverageStatus.PARTIAL;
    }

    private String determineTier(BigDecimal coverage, CoverageStatus status, KpiDefinition definition) {
        if (status == CoverageStatus.MISSING) return "INSUFFICIENT";
        if (status == CoverageStatus.STALE) return "LOW";
        if (coverage.compareTo(definition.highThreshold()) >= 0) return "HIGH";
        if (coverage.compareTo(definition.mediumThreshold()) >= 0) return "MEDIUM";
        if (coverage.compareTo(definition.lowThreshold()) >= 0) return "LOW";
        return "INSUFFICIENT";
    }

    private void validate(KpiInput input, KpiDefinition definition) {
        if (input.kpiName() == null || input.kpiName().isBlank()) throw new IllegalArgumentException("kpiName é obrigatório");
        if (input.period() == null || input.period().isBlank()) throw new IllegalArgumentException("period é obrigatório");
        if (definition.expectedCount() < 0) throw new IllegalArgumentException("expectedCount não pode ser negativo");
        if (input.observedCount() != null && (input.observedCount() < 0 || input.observedCount() > definition.expectedCount())) {
            throw new IllegalArgumentException("Deve valer 0 <= observedCount <= expectedCount");
        }
        if (input.indicatorValue() != null && input.indicatorValue().signum() < 0) {
            throw new IllegalArgumentException("indicatorValue não pode ser negativo");
        }
        if (input.lastUpdateDate() != null && input.referenceDate() != null && input.lastUpdateDate().isAfter(input.referenceDate())) {
            throw new IllegalArgumentException("lastUpdateDate não pode ser futura em relação à referenceDate");
        }
    }
}
