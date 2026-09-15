package org.espm.indicecoberturakpi.config;

import jakarta.annotation.PostConstruct;
import org.espm.indicecoberturakpi.domain.ExpectedCountMode;
import org.espm.indicecoberturakpi.domain.KpiDefinition;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@ConfigurationProperties(prefix = "kpi.coverage")
public class KpiCoverageProperties {
    private Map<String, Definition> definitions = new LinkedHashMap<>();

    public Map<String, Definition> getDefinitions() {
        return definitions;
    }

    public void setDefinitions(Map<String, Definition> definitions) {
        this.definitions = definitions;
    }

    @PostConstruct
    void validateConfiguration() {
        if (definitions == null || definitions.isEmpty()) {
            throw new IllegalStateException("É necessário configurar ao menos um KPI");
        }

        Map<String, Definition> normalized = new LinkedHashMap<>();
        definitions.forEach((rawName, definition) -> {
            String name = normalizeName(rawName);
            if (name.isBlank()) {
                throw new IllegalStateException("Nome de KPI não pode ser vazio");
            }
            validate(name, definition);
            if (normalized.put(name, definition) != null) {
                throw new IllegalStateException("Configuração duplicada para KPI: " + name);
            }
        });
        definitions = normalized;
    }

    public KpiDefinition definitionFor(String kpiName) {
        String normalized = normalizeName(kpiName);
        Definition definition = definitions.get(normalized);
        if (definition == null) {
            throw new IllegalArgumentException("KPI não configurado: " + kpiName);
        }
        return new KpiDefinition(
                normalized,
                definition.getUnit(),
                definition.getExpectedCount(),
                definition.getExpectedCountMode(),
                definition.getSource(),
                definition.getUpdateWindow(),
                definition.getHighThreshold(),
                definition.getMediumThreshold(),
                definition.getLowThreshold());
    }

    static String normalizeName(String name) {
        return name == null ? "" : name.trim().toUpperCase(Locale.ROOT);
    }

    private void validate(String name, Definition definition) {
        if (definition == null) {
            throw new IllegalStateException("Configuração ausente para KPI: " + name);
        }
        if (definition.getUnit() == null || definition.getUnit().isBlank()) {
            throw new IllegalStateException("Unidade ausente para KPI: " + name);
        }
        if (definition.getExpectedCountMode() == null) {
            throw new IllegalStateException("expected-count-mode é obrigatório para KPI: " + name);
        }
        if (definition.getExpectedCountMode() == ExpectedCountMode.CONFIGURED
                && (definition.getExpectedCount() == null || definition.getExpectedCount() < 0)) {
            throw new IllegalStateException("expected-count deve ser >= 0 quando o modo é CONFIGURED: " + name);
        }
        if (definition.getExpectedCountMode() == ExpectedCountMode.SOURCE && definition.getExpectedCount() != null) {
            throw new IllegalStateException("expected-count deve ser omitido quando o modo é SOURCE: " + name);
        }
        if (definition.getSource() == null || definition.getSource().isBlank()) {
            throw new IllegalStateException("source é obrigatório para KPI: " + name);
        }
        if (definition.getUpdateWindow() == null || definition.getUpdateWindow().isZero() || definition.getUpdateWindow().isNegative()) {
            throw new IllegalStateException("update-window deve ser positivo para KPI: " + name);
        }
        validateThreshold(name, "high", definition.getHighThreshold());
        validateThreshold(name, "medium", definition.getMediumThreshold());
        validateThreshold(name, "low", definition.getLowThreshold());
        if (definition.getHighThreshold().compareTo(definition.getMediumThreshold()) < 0
                || definition.getMediumThreshold().compareTo(definition.getLowThreshold()) < 0) {
            throw new IllegalStateException("Limiares devem obedecer high >= medium >= low para KPI: " + name);
        }
    }

    private void validateThreshold(String name, String label, BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalStateException("Limite " + label + " deve estar entre 0 e 100 para KPI: " + name);
        }
    }

    public static class Definition {
        private String unit = "count";
        private Integer expectedCount;
        private ExpectedCountMode expectedCountMode = ExpectedCountMode.CONFIGURED;
        private String source;
        private Duration updateWindow = Duration.ofDays(1);
        private BigDecimal highThreshold = new BigDecimal("90.00");
        private BigDecimal mediumThreshold = new BigDecimal("70.00");
        private BigDecimal lowThreshold = new BigDecimal("50.00");

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
        public Integer getExpectedCount() { return expectedCount; }
        public void setExpectedCount(Integer expectedCount) { this.expectedCount = expectedCount; }
        public ExpectedCountMode getExpectedCountMode() { return expectedCountMode; }
        public void setExpectedCountMode(ExpectedCountMode expectedCountMode) { this.expectedCountMode = expectedCountMode; }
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
