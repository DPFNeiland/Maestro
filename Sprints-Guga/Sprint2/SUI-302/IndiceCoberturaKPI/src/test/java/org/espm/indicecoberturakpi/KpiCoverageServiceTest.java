package org.espm.indicecoberturakpi;

import org.espm.indicecoberturakpi.domain.KpiInput;
import org.espm.indicecoberturakpi.domain.KpiCoverageResult;
import org.espm.indicecoberturakpi.service.KpiCoverageService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class KpiCoverageServiceTest {

    private final KpiCoverageService service = new KpiCoverageService();

    @Test
    void shouldHandleTotalCoverage() {
        KpiInput input = new KpiInput("ROI", "2026-09", 100, 100, LocalDate.now(), false);
        KpiCoverageResult result = service.evaluateCoverage(input);

        assertTrue(result.isConclusive());
        assertEquals("HIGH", result.confidenceTier());
        assertEquals(0, new BigDecimal("100.00").compareTo(result.coveragePercentage()));
    }

    @Test
    void shouldHandlePartialCoverage() {
        KpiInput input = new KpiInput("ROI", "2026-09", 100, 75, LocalDate.now(), false);
        KpiCoverageResult result = service.evaluateCoverage(input);

        assertTrue(result.isConclusive());
        assertEquals("MEDIUM", result.confidenceTier());
    }

    @Test
    void shouldHandleInsufficientCoverageAndMissingData() {
        KpiInput input = new KpiInput("ROI", "2026-09", 100, 20, LocalDate.now(), true);
        KpiCoverageResult result = service.evaluateCoverage(input);

        assertFalse(result.isConclusive());
        assertEquals("INSUFFICIENT", result.confidenceTier());
        assertTrue(result.sourceDataMissing());
    }
}