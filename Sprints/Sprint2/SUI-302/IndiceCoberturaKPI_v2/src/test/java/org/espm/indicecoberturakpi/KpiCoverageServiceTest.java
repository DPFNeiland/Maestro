package org.espm.indicecoberturakpi;

import org.espm.indicecoberturakpi.config.KpiCoverageProperties;
import org.espm.indicecoberturakpi.domain.CoverageStatus;
import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.espm.indicecoberturakpi.domain.KpiInput;
import org.espm.indicecoberturakpi.service.KpiCoverageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KpiCoverageServiceTest {
    private KpiCoverageService service;

    @BeforeEach
    void setUp() {
        KpiCoverageProperties properties = new KpiCoverageProperties();
        KpiCoverageProperties.Definition definition = new KpiCoverageProperties.Definition();
        definition.setUnit("%");
        definition.setExpectedCount(100);
        definition.setSource("backend/kpi/roi");
        definition.setUpdateWindow(Duration.ofDays(1));
        properties.setDefinitions(Map.of("ROI", definition));
        service = new KpiCoverageService(properties);
    }

    @Test
    void shouldHandleTotalCoverage() {
        KpiCoverageResult result = service.evaluateCoverage("tenant-a",
                new KpiInput("ROI", "2026-09", BigDecimal.valueOf(3.2), 100,
                        LocalDate.of(2026, 9, 14), LocalDate.of(2026, 9, 14)));
        assertEquals(CoverageStatus.AVAILABLE, result.status());
        assertTrue(result.conclusive());
        assertEquals("HIGH", result.confidenceTier());
        assertEquals(new BigDecimal("100.00"), result.coveragePercentage());
    }

    @Test
    void shouldHandlePartialCoverageAtBoundary() {
        KpiCoverageResult result = service.evaluateCoverage("tenant-a",
                new KpiInput("ROI", "2026-09", BigDecimal.ZERO, 70,
                        LocalDate.of(2026, 9, 14), LocalDate.of(2026, 9, 14)));
        assertEquals(CoverageStatus.PARTIAL, result.status());
        assertTrue(result.conclusive());
        assertEquals("MEDIUM", result.confidenceTier());
    }

    @Test
    void shouldHandleInsufficientCoverage() {
        KpiCoverageResult result = service.evaluateCoverage("tenant-a",
                new KpiInput("ROI", "2026-09", BigDecimal.ZERO, 49,
                        LocalDate.of(2026, 9, 14), LocalDate.of(2026, 9, 14)));
        assertFalse(result.conclusive());
        assertEquals("INSUFFICIENT", result.confidenceTier());
    }

    @Test
    void shouldMarkMissingWithoutClientFlag() {
        KpiCoverageResult result = service.evaluateCoverage("tenant-a",
                new KpiInput("ROI", "2026-09", null, null,
                        null, LocalDate.of(2026, 9, 14)));
        assertEquals(CoverageStatus.MISSING, result.status());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldMarkStaleUsingControlledReferenceDate() {
        KpiCoverageResult result = service.evaluateCoverage("tenant-a",
                new KpiInput("ROI", "2026-09", BigDecimal.ONE, 100,
                        LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 14)));
        assertEquals(CoverageStatus.STALE, result.status());
        assertFalse(result.conclusive());
    }

    @Test
    void shouldRejectObservedOutsideExpectedRange() {
        assertThrows(IllegalArgumentException.class, () -> service.evaluateCoverage("tenant-a",
                new KpiInput("ROI", "2026-09", BigDecimal.ONE, 101,
                        LocalDate.of(2026, 9, 14), LocalDate.of(2026, 9, 14))));
    }
}
