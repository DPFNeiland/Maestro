package org.espm.indicecoberturakpi;

import org.espm.indicecoberturakpi.config.KpiCoverageProperties;
import org.espm.indicecoberturakpi.domain.*;
import org.espm.indicecoberturakpi.integration.KpiDataProvider;
import org.espm.indicecoberturakpi.error.KpiSourceException;
import org.espm.indicecoberturakpi.security.AuthenticatedTenant;
import org.espm.indicecoberturakpi.service.KpiCoverageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KpiCoverageServiceTest {
    private static final Instant REFERENCE = Instant.parse("2026-09-14T12:00:00Z");
    private KpiCoverageProperties properties;
    private FakeProvider provider;
    private KpiCoverageService service;
    private AuthenticatedTenant tenant;

    @BeforeEach
    void setUp() {
        properties = new KpiCoverageProperties();
        KpiCoverageProperties.Definition definition = new KpiCoverageProperties.Definition();
        definition.setUnit("%");
        definition.setExpectedCountMode(ExpectedCountMode.SOURCE);
        definition.setSource("http://source.test/kpi/roi");
        definition.setUpdateWindow(Duration.ofHours(24));
        definition.setHighThreshold(new BigDecimal("90"));
        definition.setMediumThreshold(new BigDecimal("70"));
        definition.setLowThreshold(new BigDecimal("50"));
        properties.setDefinitions(Map.of("ROI", definition));
        properties.validateConfiguration();
        provider = new FakeProvider();
        Clock clock = Clock.fixed(REFERENCE, ZoneOffset.UTC);
        service = new KpiCoverageService(properties, provider, clock);
        tenant = new AuthenticatedTenant("tenant-a", "user-a");
    }

    @Test
    void shouldHandleTotalCoverage() {
        provider.snapshot = new KpiSnapshot(BigDecimal.valueOf(3.2), 100, 100, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.AVAILABLE, result.status());
        assertTrue(result.conclusive());
        assertEquals("HIGH", result.coverageTier());
        assertEquals(new BigDecimal("100.00"), result.coveragePercentage());
        assertEquals("tenant-a", provider.lastTenantId);
        assertEquals("2026-09", provider.lastPeriod);
        assertEquals("jwt-token", provider.lastBearerToken);
    }

    @Test
    void shouldHandlePartialCoverageAtBoundary() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ZERO, 70, 100, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.PARTIAL, result.status());
        assertTrue(result.conclusive());
        assertEquals("MEDIUM", result.coverageTier());
    }

    @Test
    void shouldHandleThresholdBeforeRounding() {
        KpiCoverageProperties.Definition definition = properties.getDefinitions().get("ROI");
        definition.setMediumThreshold(new BigDecimal("70.00"));
        definition.setHighThreshold(new BigDecimal("90.00"));
        definition.setLowThreshold(new BigDecimal("50.00"));
        provider.snapshot = new KpiSnapshot(BigDecimal.ZERO, 69999999, 100000000, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals("INSUFFICIENT", result.coverageTier());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldHandleZeroAsValidObservation() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ZERO, 0, 100, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.PARTIAL, result.status());
        assertEquals(new BigDecimal("0.00"), result.coveragePercentage());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldHandleNotApplicableBeforeMissing() {
        provider.snapshot = new KpiSnapshot(null, null, 0, null);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.NOT_APPLICABLE, result.status());
        assertEquals("NOT_APPLICABLE", result.coverageTier());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldMarkMissing() {
        provider.snapshot = new KpiSnapshot(null, null, 100, null);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.MISSING, result.status());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldMarkStaleExactlyAfterBoundary() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ONE, 100, 100,
                REFERENCE.minus(Duration.ofHours(24)).minusNanos(1));
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.STALE, result.status());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldAcceptFreshAtExactBoundary() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ONE, 100, 100,
                REFERENCE.minus(Duration.ofHours(24)));
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.AVAILABLE, result.status());
    }

    @Test
    void shouldMarkMissingAsStaleWhenTimestampIsAbsent() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ONE, 100, 100, null);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(CoverageStatus.STALE, result.status());
    }

    @Test
    void shouldRejectObservedOutsideExpectedRange() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ONE, 101, 100, REFERENCE);
        assertThrows(KpiSourceException.class, () -> service.evaluateCoverage(tenant, input()));
    }

    @Test
    void shouldAllowNegativeIndicatorValueWhenKpiAllowsIt() {
        provider.snapshot = new KpiSnapshot(new BigDecimal("-12.50"), 100, 100, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(new BigDecimal("-12.50"), result.indicatorValue());
    }

    @Test
    void shouldRejectObservationWithoutIndicatorValue() {
        provider.snapshot = new KpiSnapshot(null, 10, 100, REFERENCE);
        assertThrows(KpiSourceException.class, () -> service.evaluateCoverage(tenant, input()));
    }

    @Test
    void shouldUseDynamicExpectedCountFromSource() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ONE, 45, 50, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(50, result.expectedCount());
        assertEquals(new BigDecimal("90.00"), result.coveragePercentage());
        assertEquals("HIGH", result.coverageTier());
    }

    @Test
    void shouldRejectMissingExpectedCountFromSourceMode() {
        provider.snapshot = new KpiSnapshot(null, null, null, null);
        assertEquals(KpiSourceException.Kind.INVALID_RESPONSE,
                assertThrows(KpiSourceException.class, () -> service.evaluateCoverage(tenant, input())).getKind());
    }

    @Test
    void shouldUseServerClockAndIgnoreClientReferenceBecauseRequestHasNoReferenceField() {
        provider.snapshot = new KpiSnapshot(BigDecimal.ONE, 100, 100, REFERENCE);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());
        assertEquals(REFERENCE, result.referenceDate());
    }

    @Test
    void shouldMarkZeroExpectedPopulationAsNotApplicable() {
        provider.snapshot = new KpiSnapshot(null, 0, 0, null);
        KpiCoverageResult result = service.evaluateCoverage(tenant, input());

        assertEquals(CoverageStatus.NOT_APPLICABLE, result.status());
        assertFalse(result.conclusive());
        assertEquals(BigDecimal.ZERO.setScale(2), result.coveragePercentage());
    }

    private KpiInput input() {
        return new KpiInput("ROI", "2026-09");
    }

    static class FakeProvider implements KpiDataProvider {
        KpiSnapshot snapshot;
        String lastTenantId;
        String lastPeriod;

        @Override
        public KpiSnapshot fetch(String tenantId, String period, KpiDefinition definition) {
            this.lastTenantId = tenantId;
            this.lastPeriod = period;
            return snapshot;
        }
    }
}
