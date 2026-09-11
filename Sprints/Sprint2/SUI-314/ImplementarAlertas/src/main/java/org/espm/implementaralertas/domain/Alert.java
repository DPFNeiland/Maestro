package org.espm.implementaralertas.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record Alert(
        UUID alertId,
        String tenantId,
        String period,
        AlertCategory category,
        Severity severity,
        String evidence,
        LocalDateTime timestamp,
        AlertStatus status,
        LocalDateTime resolvedAt
) {
    public static Alert createOpenAlert(String tenantId, String period, AlertCategory category, Severity severity, String evidence) {
        return new Alert(
                UUID.randomUUID(),
                tenantId,
                period,
                category,
                severity,
                evidence,
                LocalDateTime.now(),
                AlertStatus.OPEN,
                null
        );
    }

    public enum AlertCategory {
        BUDGET_EXCEEDED, LICENSE_EXPIRED, MISSING_INVOICE
    }

    public enum Severity {
        WARNING, HIGH, CRITICAL
    }

    public enum AlertStatus {
        OPEN, RESOLVED
    }
}