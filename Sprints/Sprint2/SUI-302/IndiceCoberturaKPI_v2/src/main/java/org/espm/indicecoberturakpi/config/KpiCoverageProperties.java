package org.espm.indicecoberturakpi.config;

import org.espm.indicecoberturakpi.domain.KpiDefinition;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "kpi.coverage")
public class KpiCoverageProperties {
    private Map<String, Definition> definitions = new HashMap<>();

    public Map<String, Definition> getDefinitions() {
        return definitions;
    }

    public void setDefinitions(Map<String, Definition> definitions) {
        this.definitions = definitions;
    }

    public KpiDefinition definitionFor(String kpiName) {
        Definition definition = definitions.get(kpiName);
        if (definition == null) {
            throw new IllegalArgumentException("KPI não configurado: " + kpiName);
        }
        return new KpiDefinition(
                kpiName,
                definition.getUnit(),
                definition.getExpectedCount(),
                definition.getSource(),
                definition.getUpdateWindow(),
                definition.getHighThreshold(),
                definition.getMediumThreshold(),
                definition.getLowThreshold());
    }

    public static class Definition {
        private String unit = "count";
        private int expectedCount;
        private String source = "unknown";
        private Duration updateWindow = Duration.ofDays(1);
        private BigDecimal highThreshold = new BigDecimal("90.00");
        private BigDecimal mediumThreshold = new BigDecimal("70.00");
        private BigDecimal lowThreshold = new BigDecimal("50.00");

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public int getExpectedCount() { return expectedCount; }
        public void setExpectedCount(int expectedCount) { this.expectedCount = expectedCount; }
        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }
        public Duration getUpdateWindow() { return updateWindow; }
        public void setUpdateWindow(Duration updateWindow) { this.updateWindow = updateWindow; }
        public BigDecimal getHighThreshold() { return highThreshold; }
        public void setHighThreshold(BigDecimal highThreshold) { this.highThreshold = highThreshold; }
        public BigDecimal getMediumThreshold() { return mediumThreshold; }
        public void setMediumThreshold(BigDecimal mediumThreshold) { this.mediumThreshold = mediumThreshold; }
        public BigDecimal getLowThreshold() { return lowThreshold; }
        public void setLowThreshold(BigDecimal lowThreshold) { this.lowThreshold = lowThreshold; }
    }
}
