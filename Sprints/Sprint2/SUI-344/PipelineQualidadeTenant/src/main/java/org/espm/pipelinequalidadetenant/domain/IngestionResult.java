package org.espm.pipelinequalidadetenant.domain;

import java.util.List;

public record IngestionResult(
        int acceptedCount,
        int rejectedCount,
        int correctedCount,
        int pendingCount,
        List<String> rejectionReasons,
        List<String> auditLogs
) {}