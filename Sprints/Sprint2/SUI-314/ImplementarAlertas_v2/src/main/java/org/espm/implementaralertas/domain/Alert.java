package org.espm.implementaralertas.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(
        name = "alerts",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_alert_deduplication_key",
                columnNames = "deduplication_key"
        )
)
public class Alert {

    @Id
    private UUID alertId;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false, length = 20)
    private String period;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AlertCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Severity severity;

    @Column(nullable = false, length = 255)
    private String cause;

    @Column(nullable = false, length = 500)
    private String recommendedAction;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 150)
    private String sourceReference;

    @Convert(converter = EvidenceConverter.class)
    @Column(nullable = false, length = 4000)
    private Map<String, String> evidence = new LinkedHashMap<>();

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertStatus status;

    @Column(name = "deduplication_key", nullable = false, length = 400)
    private String deduplicationKey;

    protected Alert() {
    }

    private Alert(
            String tenantId,
            String period,
            AlertCategory category,
            Severity severity,
            String cause,
            String recommendedAction,
            String currency,
            String sourceReference,
            Map<String, String> evidence,
            String deduplicationKey
    ) {
        this.alertId = UUID.randomUUID();
        this.tenantId = tenantId;
        this.period = period;
        this.category = category;
        this.severity = severity;
        this.cause = cause;
        this.recommendedAction = recommendedAction;
        this.currency = currency;
        this.sourceReference = sourceReference;
        this.evidence = new LinkedHashMap<>(evidence);
        this.status = AlertStatus.OPEN;
        this.deduplicationKey = deduplicationKey;
    }

    public static Alert createOpenAlert(
            String tenantId,
            String period,
            AlertCategory category,
            Severity severity,
            String cause,
            String recommendedAction,
            String currency,
            String sourceReference,
            Map<String, String> evidence
    ) {
        String deduplicationKey = String.join("|", tenantId, period, category.name(), sourceReference);
        return new Alert(
                tenantId,
                period,
                category,
                severity,
                cause,
                recommendedAction,
                currency,
                sourceReference,
                evidence,
                deduplicationKey
        );
    }

    @PrePersist
    void initializeCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void resolve() {
        if (status == AlertStatus.RESOLVED) {
            return;
        }
        status = AlertStatus.RESOLVED;
        resolvedAt = LocalDateTime.now();
    }

    public UUID getAlertId() {
        return alertId;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getPeriod() {
        return period;
    }

    public AlertCategory getCategory() {
        return category;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getCause() {
        return cause;
    }

    public String getRecommendedAction() {
        return recommendedAction;
    }

    public String getCurrency() {
        return currency;
    }

    public String getSourceReference() {
        return sourceReference;
    }

    public Map<String, String> getEvidence() {
        return Map.copyOf(evidence);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public String getDeduplicationKey() {
        return deduplicationKey;
    }

    public enum AlertCategory {
        BUDGET_EXCEEDED,
        LICENSE_EXPIRED,
        MISSING_INVOICE
    }

    public enum Severity {
        WARNING,
        HIGH,
        CRITICAL
    }

    public enum AlertStatus {
        OPEN,
        RESOLVED
    }
}
