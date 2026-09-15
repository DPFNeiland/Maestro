package org.espm.indicecoberturakpi.service;

import org.espm.indicecoberturakpi.config.KpiCoverageProperties;
import org.espm.indicecoberturakpi.domain.*;
import org.espm.indicecoberturakpi.integration.KpiDataProvider;
import org.espm.indicecoberturakpi.security.AuthenticatedTenant;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;

@Service
public class KpiCoverageService {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private final KpiCoverageProperties properties;
    private final KpiDataProvider dataProvider;
    private final Clock clock;

    public KpiCoverageService(KpiCoverageProperties properties, KpiDataProvider dataProvider, Clock clock) {
        this.properties = properties;
        this.dataProvider = dataProvider;
        this.clock = clock;
    }

    public KpiCoverageResult evaluateCoverage(AuthenticatedTenant authenticatedTenant, KpiInput input) {
        validateAuthenticatedTenant(authenticatedTenant);
        validateRequest(input);

        KpiDefinition definition = properties.definitionFor(input.kpiName());
        String period = input.period().trim();
        Instant referenceDate = Instant.now(clock);
        KpiSnapshot snapshot = dataProvider.fetch(
                authenticatedTenant.tenantId(), period, definition);

        int expectedCount = resolveExpectedCount(snapshot, definition);
        validateSnapshot(snapshot, expectedCount, referenceDate);

        CoverageStatus status = determineStatus(snapshot, definition, referenceDate, expectedCount);
        BigDecimal coverage = calculateCoverage(snapshot.observedCount(), expectedCount);
        String tier = determineTier(coverage, status, definition);
        boolean conclusive = status == CoverageStatus.AVAILABLE
                && coverage.compareTo(definition.mediumThreshold()) >= 0;

        String rule = "Coverage = (Observed / Expected) * 100; limites comparados antes do arredondamento; "
                + "NOT_APPLICABLE precede ausência; dados desatualizados prevalecem sobre a classificação de cobertura.";
        String bands = String.format(
                "HIGH >= %s; MEDIUM >= %s; LOW >= %s; INSUFFICIENT < %s; STALE após %s; NOT_APPLICABLE quando expected=0",
                definition.highThreshold(), definition.mediumThreshold(), definition.lowThreshold(),
                definition.lowThreshold(), definition.updateWindow());

        return new KpiCoverageResult(
                authenticatedTenant.tenantId(),
                definition.name(),
                period,
                definition.unit(),
                snapshot.indicatorValue(),
                coverage.setScale(2, RoundingMode.HALF_UP),
                tier,
                status,
                conclusive,
                expectedCount,
                snapshot.observedCount(),
                snapshot.lastUpdatedAt(),
                referenceDate,
                definition.source(),
                rule,
                bands);
    }

    private int resolveExpectedCount(KpiSnapshot snapshot, KpiDefinition definition) {
        if (definition.expectedCountMode() == ExpectedCountMode.SOURCE) {
            if (snapshot.expectedCount() == null) {
                throw new org.espm.indicecoberturakpi.error.KpiSourceException(
                        org.espm.indicecoberturakpi.error.KpiSourceException.Kind.INVALID_RESPONSE,
                        "A fonte do KPI deve informar expectedCount para o modo SOURCE: " + definition.name());
            }
            return snapshot.expectedCount();
        }
        return definition.expectedCount();
    }

    private BigDecimal calculateCoverage(Integer observedCount, int expectedCount) {
        if (expectedCount == 0 || observedCount == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(observedCount)
                .divide(BigDecimal.valueOf(expectedCount), 12, RoundingMode.HALF_UP)
                .multiply(HUNDRED);
    }

    private CoverageStatus determineStatus(KpiSnapshot snapshot, KpiDefinition definition, Instant referenceDate, int expectedCount) {
        if (expectedCount == 0) {
            return CoverageStatus.NOT_APPLICABLE;
        }
        if (snapshot.observedCount() == null) {
            return CoverageStatus.MISSING;
        }
        if (snapshot.lastUpdatedAt() == null) {
            return CoverageStatus.STALE;
        }
        if (snapshot.lastUpdatedAt().plus(definition.updateWindow()).isBefore(referenceDate)) {
            return CoverageStatus.STALE;
        }
        return snapshot.observedCount() == expectedCount ? CoverageStatus.AVAILABLE : CoverageStatus.PARTIAL;
    }

    private String determineTier(BigDecimal coverage, CoverageStatus status, KpiDefinition definition) {
        return switch (status) {
            case NOT_APPLICABLE -> "NOT_APPLICABLE";
            case MISSING -> "INSUFFICIENT";
            case STALE -> "LOW";
            case AVAILABLE, PARTIAL -> {
                if (coverage.compareTo(definition.highThreshold()) >= 0) yield "HIGH";
                if (coverage.compareTo(definition.mediumThreshold()) >= 0) yield "MEDIUM";
                if (coverage.compareTo(definition.lowThreshold()) >= 0) yield "LOW";
                yield "INSUFFICIENT";
            }
        };
    }

    private void validateAuthenticatedTenant(AuthenticatedTenant authenticatedTenant) {
        if (authenticatedTenant == null
                || authenticatedTenant.tenantId() == null || authenticatedTenant.tenantId().isBlank()
                || authenticatedTenant.subject() == null || authenticatedTenant.subject().isBlank()) {
            throw new IllegalArgumentException("Contexto de autenticação incompleto");
        }
    }

    private void validateRequest(KpiInput input) {
        if (input == null) throw new IllegalArgumentException("Payload é obrigatório");
        if (input.kpiName() == null || input.kpiName().isBlank()) throw new IllegalArgumentException("kpiName é obrigatório");
        if (input.period() == null || input.period().isBlank()) throw new IllegalArgumentException("period é obrigatório");
    }

    private void validateSnapshot(KpiSnapshot snapshot, int expectedCount, Instant referenceDate) {
        if (snapshot == null) {
            throw sourceDataError("A fonte do KPI não retornou um snapshot");
        }
        if (expectedCount < 0) {
            throw sourceDataError("expectedCount não pode ser negativo");
        }
        if (snapshot.observedCount() != null
                && (snapshot.observedCount() < 0 || snapshot.observedCount() > expectedCount)) {
            throw sourceDataError("Deve valer 0 <= observedCount <= expectedCount");
        }
        if (snapshot.expectedCount() != null && snapshot.expectedCount() < 0) {
            throw sourceDataError("expectedCount da fonte não pode ser negativo");
        }
        if (snapshot.lastUpdatedAt() != null && snapshot.lastUpdatedAt().isAfter(referenceDate)) {
            throw sourceDataError("lastUpdatedAt da fonte não pode ser futura");
        }
        if (snapshot.indicatorValue() == null && snapshot.observedCount() != null) {
            throw sourceDataError("indicatorValue é obrigatório quando há observação");
        }
    }

    private org.espm.indicecoberturakpi.error.KpiSourceException sourceDataError(String message) {
        return new org.espm.indicecoberturakpi.error.KpiSourceException(
                org.espm.indicecoberturakpi.error.KpiSourceException.Kind.INVALID_RESPONSE, message);
    }
}
