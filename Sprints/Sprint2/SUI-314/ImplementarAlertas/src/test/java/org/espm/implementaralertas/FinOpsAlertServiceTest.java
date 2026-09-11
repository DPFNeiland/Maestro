package org.espm.implementaralertas;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.espm.implementaralertas.service.FinOpsAlertService;
import org.espm.implementaralertas.strategy.BudgetAlertStrategy;
import org.espm.implementaralertas.strategy.LicenseExpirationStrategy;
import org.espm.implementaralertas.strategy.MissingInvoiceStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinOpsAlertServiceTest {

    private FinOpsAlertService alertService;

    @BeforeEach
    void setUp() {
        // Instancia manualmente as estratégias para o teste unitário do motor
        alertService = new FinOpsAlertService(List.of(
                new BudgetAlertStrategy(),
                new LicenseExpirationStrategy(),
                new MissingInvoiceStrategy()
        ));
    }

    @Test
    void deveDispararAlertaDeOrcamentoEExpiracaoDeLicenca() {
        var context = new TenantFinOpsContext(
                "tenant_test",
                "2026-09",
                new BigDecimal("9500.00"),
                new BigDecimal("10000.00"),
                LocalDate.now().minusDays(1), // Licença expirada ontem
                false
        );

        List<Alert> alerts = alertService.evaluateAll(context);

        assertEquals(2, alerts.size());
        assertTrue(alerts.stream().anyMatch(a -> a.category() == Alert.AlertCategory.BUDGET_EXCEEDED));
        assertTrue(alerts.stream().anyMatch(a -> a.category() == Alert.AlertCategory.LICENSE_EXPIRED));
    }

    @Test
    void deveDispararAlertaDeFaturaAusenteSemAssumirCustoZero() {
        var context = new TenantFinOpsContext(
                "tenant_test",
                "2026-09",
                BigDecimal.ZERO,
                new BigDecimal("10000.00"),
                LocalDate.now().plusDays(30),
                true // Fatura ausente
        );

        List<Alert> alerts = alertService.evaluateAll(context);

        assertEquals(1, alerts.size());
        assertEquals(Alert.AlertCategory.MISSING_INVOICE, alerts.get(0).category());
    }

    @Test
    void naoDeveGerarAlertasNoCenarioSemViolacoes() {
        var context = new TenantFinOpsContext(
                "tenant_test",
                "2026-09",
                new BigDecimal("2000.00"),
                new BigDecimal("10000.00"),
                LocalDate.now().plusDays(30),
                false
        );

        List<Alert> alerts = alertService.evaluateAll(context);

        assertTrue(alerts.isEmpty());
    }
}