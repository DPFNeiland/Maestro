package org.espm.consolidarcusto_finopsia.domain;

public record FinOpsGroupingKey(
        String period,
        String tenant,
        String department,
        String toolOrModel
) {}