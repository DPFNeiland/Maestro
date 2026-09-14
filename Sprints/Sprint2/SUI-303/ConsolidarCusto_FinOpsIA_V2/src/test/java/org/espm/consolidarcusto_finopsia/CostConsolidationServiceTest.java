package org.espm.consolidarcusto_finopsia;

import org.espm.consolidarcusto_finopsia.domain.ConsolidationResult;
import org.espm.consolidarcusto_finopsia.domain.CostParcel;
import org.espm.consolidarcusto_finopsia.domain.FinOpsGroupingKey;
import org.espm.consolidarcusto_finopsia.service.CostConsolidationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CostConsolidationServiceTest {

    private final CostConsolidationService service = new CostConsolidationService();

    @Test
    void shouldConsolidateAndReconcileSuccessfully() {
        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-A", "TI", "GPT-4", "API", new BigDecimal("100.00"), "USD"),
                new CostParcel("p2", "tenant-A", "TI", "Copilot", "LICENSE", new BigDecimal("50.00"), "USD")
        );

        ConsolidationResult result = service.consolidate(parcels, "tenant-A", "2026-09", new BigDecimal("150.00"));

        assertTrue(result.isReconciled());
        assertEquals(0, new BigDecimal("150.00").compareTo(result.totalReconciledAmount()));

        // Verifica se a licença foi agrupada separadamente
        FinOpsGroupingKey licenseKey = new FinOpsGroupingKey("2026-09", "tenant-A", "TI", "FIXED_LICENSE");
        assertTrue(result.consolidatedCosts().containsKey(licenseKey));
    }

    @Test
    void shouldRejectCrossTenantParcels() {
        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-B", "TI", "GPT-4", "API", new BigDecimal("100.00"), "USD")
        );

        ConsolidationResult result = service.consolidate(parcels, "tenant-A", "2026-09", null);

        assertEquals(0, result.totalReconciledAmount().compareTo(BigDecimal.ZERO));
        assertTrue(result.auditLogs().stream().anyMatch(log -> log.contains("pertence a outro tenant")));
    }

    @Test
    void shouldHandleMissingSourceWithoutConvertingToZero() {
        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-A", "MKT", "Midjourney", "API", null, "USD")
        );

        ConsolidationResult result = service.consolidate(parcels, "tenant-A", "2026-09", null);

        assertEquals(1, result.missingSources().size());
        assertEquals(0, result.totalReconciledAmount().compareTo(BigDecimal.ZERO));
        assertTrue(result.auditLogs().stream().anyMatch(log -> log.contains("Não convertido para zero")));
    }
}