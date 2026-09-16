package org.espm.consolidarcusto_finopsia;

import org.espm.consolidarcusto_finopsia.domain.*;
import org.espm.consolidarcusto_finopsia.integration.ExchangeRateProvider;
import org.espm.consolidarcusto_finopsia.integration.IndependentExpectedTotalProvider;
import org.espm.consolidarcusto_finopsia.service.CostConsolidationService;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CostConsolidationServiceTest {
    private CostConsolidationService service;

    @BeforeEach
    void setUp() {
        ExchangeRateProvider fx = (from, to) -> switch (from.toUpperCase()) {
            case "USD" -> new ExchangeRate("USD", to, BigDecimal.ONE, LocalDate.of(2026, 9, 15), "TEST");
            case "BRL" -> new ExchangeRate("BRL", to, new BigDecimal("0.20"), LocalDate.of(2026, 9, 15), "TEST");
            default -> throw new IllegalArgumentException("Taxa não configurada");
        };
        IndependentExpectedTotalProvider expected = (tenant, period) -> new BigDecimal("110.00");
        service = new CostConsolidationService(fx, expected);
    }

    @Test
    void shouldConsolidateAndReconcileAgainstIndependentSource() {
        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-A", "TI", "GPT-4", ComponentType.GATEWAY, new BigDecimal("100.00"), "USD"),
                new CostParcel("p2", "tenant-A", "TI", "Copilot", ComponentType.LICENSE, new BigDecimal("50.00"), "BRL")
        );

        ConsolidationResult result = service.consolidate(parcels, "tenant-A", "2026-09");

        assertTrue(result.isReconciled());
        assertEquals(0, new BigDecimal("110.00").compareTo(result.calculatedTotalAmount()));
        assertEquals(ConsolidationStatus.COMPLETE, result.status());
        assertEquals("0.20", result.exchangeRates().get("BRL").rate().toPlainString());
    }

    @Test
    void shouldRejectCrossTenantParcel() {
        ExchangeRateProvider fx = Mockito.mock(ExchangeRateProvider.class);
        IndependentExpectedTotalProvider expected = Mockito.mock(IndependentExpectedTotalProvider.class);
        CostConsolidationService isolatedService = new CostConsolidationService(fx, expected);

        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-B", "TI", "GPT-4", ComponentType.GATEWAY, new BigDecimal("100.00"), "USD")
        );

        ConsolidationResult result = isolatedService.consolidate(parcels, "tenant-A", "2026-09");

        assertEquals(BigDecimal.ZERO, result.calculatedTotalAmount());
        assertEquals(ConsolidationStatus.INVALID, result.status());
        assertTrue(result.rejectedParcels().stream().anyMatch(v -> v.contains("tenant")));
        assertFalse(result.isReconciled());
        Mockito.verifyNoInteractions(fx, expected);
    }

    @Test
    void shouldKeepMissingSourceOutOfTotalAndMarkPartial() {
        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-A", "MKT", "Midjourney", ComponentType.GATEWAY, null, "USD"),
                new CostParcel("p2", "tenant-A", "MKT", "GPT-4", ComponentType.GATEWAY, new BigDecimal("50.00"), "USD")
        );

        ConsolidationResult result = service.consolidate(parcels, "tenant-A", "2026-09");

        assertEquals(new BigDecimal("50.00"), result.calculatedTotalAmount());
        assertEquals(ConsolidationStatus.PARTIAL, result.status());
        assertEquals(List.of("p1"), result.missingSources());
        assertFalse(result.isReconciled());
    }

    @Test
    void shouldRejectDuplicateParcelIds() {
        List<CostParcel> parcels = List.of(
                new CostParcel("p1", "tenant-A", "TI", "GPT-4", ComponentType.GATEWAY, new BigDecimal("100.00"), "USD"),
                new CostParcel("p1", "tenant-A", "TI", "GPT-4", ComponentType.GATEWAY, new BigDecimal("10.00"), "USD")
        );

        ConsolidationResult result = service.consolidate(parcels, "tenant-A", "2026-09");

        assertEquals(new BigDecimal("100.00"), result.calculatedTotalAmount());
        assertEquals(ConsolidationStatus.PARTIAL, result.status());
        assertEquals(1, result.rejectedParcels().size());
    }

    @Test
    void shouldRejectInvalidPeriod() {
        assertThrows(IllegalArgumentException.class, () ->
                service.consolidate(List.of(), "tenant-A", "2026-99"));
    }

    @Test
    void shouldRejectNegativeAmount() {
        CostParcel parcel = new CostParcel("p1", "tenant-A", "TI", "GPT-4", ComponentType.GATEWAY, new BigDecimal("-1.00"), "USD");

        IndependentExpectedTotalProvider expected = Mockito.mock(IndependentExpectedTotalProvider.class);
        ExchangeRateProvider fx = (from, to) -> new ExchangeRate("USD", "USD", BigDecimal.ONE, LocalDate.of(2026, 9, 15), "TEST");
        CostConsolidationService isolatedService = new CostConsolidationService(fx, expected);

        ConsolidationResult result = isolatedService.consolidate(List.of(parcel), "tenant-A", "2026-09");

        assertEquals(ConsolidationStatus.INVALID, result.status());
        assertNull(result.independentExpectedTotal());
        assertTrue(result.rejectedParcels().stream().anyMatch(v -> v.contains("não pode ser negativo")));
        Mockito.verifyNoInteractions(expected);
    }
}
