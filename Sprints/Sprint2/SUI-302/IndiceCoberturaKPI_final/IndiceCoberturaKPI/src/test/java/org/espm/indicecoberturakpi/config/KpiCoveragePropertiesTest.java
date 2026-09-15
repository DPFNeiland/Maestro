package org.espm.indicecoberturakpi.config;

import org.espm.indicecoberturakpi.domain.ExpectedCountMode;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;

class KpiCoveragePropertiesTest {
    @Test
    void shouldRejectInvalidThresholdOrder() {
        KpiCoverageProperties p = validProperties();
        p.getDefinitions().get("ROI").setHighThreshold(new BigDecimal("60"));
        assertThrows(IllegalStateException.class, p::validateConfiguration);
    }

    @Test
    void shouldRejectThresholdAboveHundred() {
        KpiCoverageProperties p = validProperties();
        p.getDefinitions().get("ROI").setHighThreshold(new BigDecimal("100.01"));
        assertThrows(IllegalStateException.class, p::validateConfiguration);
    }

    @Test
    void shouldRejectNonPositiveUpdateWindow() {
        KpiCoverageProperties p = validProperties();
        p.getDefinitions().get("ROI").setUpdateWindow(Duration.ZERO);
        assertThrows(IllegalStateException.class, p::validateConfiguration);
    }

    @Test
    void shouldRejectConfiguredModeWithoutExpectedCount() {
        KpiCoverageProperties p = validProperties();
        KpiCoverageProperties.Definition d = p.getDefinitions().get("ROI");
        d.setExpectedCount(null);
        d.setExpectedCountMode(ExpectedCountMode.CONFIGURED);
        assertThrows(IllegalStateException.class, p::validateConfiguration);
    }

    @Test
    void shouldRejectSourceModeWithStaticExpectedCount() {
        KpiCoverageProperties p = validProperties();
        KpiCoverageProperties.Definition d = p.getDefinitions().get("ROI");
        d.setExpectedCount(100);
        d.setExpectedCountMode(ExpectedCountMode.SOURCE);
        assertThrows(IllegalStateException.class, p::validateConfiguration);
    }

    @Test
    void shouldNormalizeKpiName() {
        KpiCoverageProperties p = validProperties();
        p.validateConfiguration();
        assertThrows(IllegalArgumentException.class, () -> p.definitionFor("NOT-FOUND"));
        assert p.definitionFor(" roi ").name().equals("ROI");
    }

    private KpiCoverageProperties validProperties() {
        KpiCoverageProperties p = new KpiCoverageProperties();
        KpiCoverageProperties.Definition d = new KpiCoverageProperties.Definition();
        d.setUnit("%");
        d.setExpectedCountMode(ExpectedCountMode.CONFIGURED);
        d.setExpectedCount(100);
        d.setSource("http://localhost:8081/api/kpi/roi");
        d.setUpdateWindow(Duration.ofHours(24));
        d.setHighThreshold(new BigDecimal("90"));
        d.setMediumThreshold(new BigDecimal("70"));
        d.setLowThreshold(new BigDecimal("50"));
        p.setDefinitions(Map.of("ROI", d));
        return p;
    }
}
