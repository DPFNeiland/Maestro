package org.espm.consolidarcusto_finopsia;

import org.espm.consolidarcusto_finopsia.domain.CostParcel;
import org.espm.consolidarcusto_finopsia.domain.ConsolidationResult;
import org.espm.consolidarcusto_finopsia.service.CostConsolidationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CostConsolidationServiceTest {

    private final CostConsolidationService service = new CostConsolidationService();

    @Test
    void shouldConsolidateFullCompositionSuccessfully() {
        List<CostParcel> parcels = List.of(
                new CostParcel("BILLING", new BigDecimal("100.00"), "USD", new BigDecimal("520.00"), new BigDecimal("5.20"), LocalDate.now(), "AWS Billing", "tenant-1", "Data Science", "GPT-4", true),
                new CostParcel("LICENSE", new BigDecimal("50.00"), "USD", new BigDecimal("260.00"), new BigDecimal("5.20"), LocalDate.now(), "JetBrains", "tenant-1", "Data Science", "IDE", true),
                new CostParcel("GATEWAY", new BigDecimal("200.00"), "BRL", new BigDecimal("200.00"), BigDecimal.ONE, LocalDate.now(), "AI Gateway", "tenant-1", "Data Science", "Claude", true)
        );

        ConsolidationResult result = service.consolidate(parcels, "2026-09");

        assertTrue(result.completeCoverage());
        assertTrue(result.reconciled());
        assertEquals(new BigDecimal("980.00"), result.totalCost());
        assertEquals(3, result.parcels().size());
    }

    @Test
    void shouldSignalIncompleteCoverageWhenSourceIsMissing() {
        List<CostParcel> parcels = List.of(
                new CostParcel("BILLING", new BigDecimal("100.00"), "USD", new BigDecimal("520.00"), new BigDecimal("5.20"), LocalDate.now(), "AWS Billing", "tenant-1", "Data Science", "GPT-4", true)
                // LICENSE e GATEWAY ausentes / indisponíveis
        );

        ConsolidationResult result = service.consolidate(parcels, "2026-09");

        assertFalse(result.completeCoverage());
        assertFalse(result.missingSourcesWarnings().isEmpty());
        assertTrue(result.reconciled());
    }
}