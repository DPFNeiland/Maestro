package org.espm.implementaralertas;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.espm.implementaralertas.repository.AlertRepository;
import org.espm.implementaralertas.service.FinOpsAlertService;
import org.espm.implementaralertas.strategy.BudgetAlertStrategy;
import org.espm.implementaralertas.strategy.LicenseExpirationStrategy;
import org.espm.implementaralertas.strategy.MissingInvoiceStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

class FinOpsAlertServiceTest {

    private AlertRepository repository;
    private FinOpsAlertService alertService;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(AlertRepository.class);
        alertService = new FinOpsAlertService(List.of(
                new BudgetAlertStrategy(new BigDecimal("0.80")),
                new LicenseExpirationStrategy(15),
                new MissingInvoiceStrategy()
        ), repository);
    }

    @Test
    void deveDispararAlertaDeOrcamentoEExpiracaoDeLicenca() {
        var context = new TenantFinOpsContext(
                "tenant_test", "2026-09", new BigDecimal("9500.00"), new BigDecimal("10000.00"), "USD",
                LocalDate.now().minusDays(1), null
        );
        var request = new org.espm.implementaralertas.dto.AlertEvaluationRequest(
                context.period(), context.currentSpend(), context.budgetLimit(), context.currency(), context.licenseExpirationDate(), null
        );

        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString())).thenReturn(java.util.Optional.empty());
        Mockito.when(repository.saveAndFlush(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Alert> alerts = alertService.evaluateAll(request, context.tenantId());

        assertEquals(2, alerts.size());
        assertTrue(alerts.stream().anyMatch(a -> a.getCategory() == Alert.AlertCategory.BUDGET_EXCEEDED));
        assertTrue(alerts.stream().anyMatch(a -> a.getCategory() == Alert.AlertCategory.LICENSE_EXPIRED));
    }

    @Test
    void deveDispararAlertaDeFaturaAusenteSemAssumirCustoZero() {
        var billing = new org.espm.implementaralertas.dto.BillingRequest(
                "MONTHLY", LocalDate.now().minusDays(2), null, "invoice-2026-09"
        );
        var request = new org.espm.implementaralertas.dto.AlertEvaluationRequest(
                "2026-09", BigDecimal.ZERO, new BigDecimal("10000.00"), "USD", LocalDate.now().plusDays(30), billing
        );

        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString())).thenReturn(java.util.Optional.empty());
        Mockito.when(repository.saveAndFlush(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Alert> alerts = alertService.evaluateAll(request, "tenant_test");

        assertEquals(1, alerts.size());
        assertEquals(Alert.AlertCategory.MISSING_INVOICE, alerts.get(0).getCategory());
        assertEquals("NOT_ZERO", alerts.get(0).getEvidence().get("costAssumption"));
    }

    @Test
    void naoDeveGerarAlertasNoCenarioSemViolacoes() {
        var request = new org.espm.implementaralertas.dto.AlertEvaluationRequest(
                "2026-09", new BigDecimal("2000.00"), new BigDecimal("10000.00"), "USD", LocalDate.now().plusDays(30),
                new org.espm.implementaralertas.dto.BillingRequest("MONTHLY", LocalDate.now().plusDays(5), LocalDate.now(), "invoice-2026-09")
        );

        List<Alert> alerts = alertService.evaluateAll(request, "tenant_test");

        assertTrue(alerts.isEmpty());
    }

    @Test
    void deveDeduplicarPelaChaveDeTenantPeriodoCategoriaEReferencia() {
        var request = new org.espm.implementaralertas.dto.AlertEvaluationRequest(
                "2026-09", new BigDecimal("9000.00"), new BigDecimal("10000.00"), "USD", LocalDate.now().plusDays(30), null
        );

        Alert existing = Alert.createOpenAlert(
                "tenant_test", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "acao", "USD", "budget:2026-09", java.util.Map.of("currentSpend", "9000")
        );

        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString()))
                .thenReturn(java.util.Optional.of(existing));

        List<Alert> alerts = alertService.evaluateAll(request, "tenant_test");

        assertEquals(1, alerts.size());
        assertSame(existing, alerts.get(0));
        Mockito.verify(repository, Mockito.never()).saveAndFlush(any());
    }
    @Test
    void deveImpedirResolucaoPorOutroTenant() {
        java.util.UUID alertId = java.util.UUID.randomUUID();
        Alert alert = Alert.createOpenAlert(
                "tenant-a", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "acao", "USD", "budget:2026-09", java.util.Map.of()
        );
        Mockito.when(repository.findById(any())).thenReturn(java.util.Optional.of(alert));

        assertThrows(IllegalArgumentException.class, () -> alertService.resolve("tenant-b", alertId));
        Mockito.verify(repository, Mockito.never()).save(any());
    }

}
