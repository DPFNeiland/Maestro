package org.espm.consolidarcusto_finopsia.domain;

import java.math.BigDecimal;
import java.util.List;

public record ConsolidationResult(
        BigDecimal totalCost,
        BigDecimal totalBilling,
        BigDecimal totalLicenses,
        BigDecimal totalGateway,
        List<CostParcel> parcels,
        boolean completeCoverage,
        List<String> missingSourcesWarnings,
        boolean reconciled
) {}