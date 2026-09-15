package org.espm.validarlgpd.domain;

public record InventoryDefinition(
        String tableName,
        String fieldName,
        String category,
        String dataSubject,
        String purpose,
        boolean necessary,
        String retentionPolicy,
        boolean presentInLogs,
        boolean exported,
        String risk,
        String migrationReference
) {}
