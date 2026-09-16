package org.espm.implementaralertas;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.BillingFrequency;
import org.espm.implementaralertas.dto.AlertEvaluationRequest;
import org.espm.implementaralertas.dto.BillingRequest;
import org.espm.implementaralertas.repository.AlertRepository;
import org.espm.implementaralertas.service.AlertPersistenceService;
import org.espm.implementaralertas.service.FinOpsAlertService;
import org.espm.implementaralertas.strategy.BudgetAlertStrategy;
import org.espm.implementaralertas.strategy.LicenseExpirationStrategy;
import org.espm.implementaralertas.strategy.MissingInvoiceStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

class FinOpsAlertServiceTest {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Sao_Paulo");
    private static final Instant FIXED_INSTANT = Instant.parse("2026-09-15T15:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, BUSINESS_ZONE);

    private AlertRepository repository;
    private FinOpsAlertService alertService;
    private AlertPersistenceService persistenceService;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(AlertRepository.class);
        persistenceService = Mockito.mock(AlertPersistenceService.class);
        alertService = new FinOpsAlertService(List.of(
                new BudgetAlertStrategy(new BigDecimal("0.80")),
                new LicenseExpirationStrategy(15, FIXED_CLOCK),
                new MissingInvoiceStrategy(FIXED_CLOCK)
        ), repository, persistenceService, FIXED_CLOCK);
        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString())).thenReturn(Optional.empty());
        Mockito.when(persistenceService.create(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private AlertEvaluationRequest request(BigDecimal spend, BigDecimal budget, String currency, LocalDate license, BillingRequest billing) {
        return new AlertEvaluationRequest("2026-09", spend, budget, currency, license, billing);
    }

    @Test
    void deveDispararAlertaDeOrcamentoEExpiracaoDeLicenca() {
        var request = request(
                new BigDecimal("9500.00"), new BigDecimal("10000.00"), "USD",
                LocalDate.of(2026, 9, 14), null
        );

        List<Alert> alerts = alertService.evaluateAll(request, "tenant_test");

        assertEquals(2, alerts.size());
        assertTrue(alerts.stream().anyMatch(a -> a.getCategory() == Alert.AlertCategory.BUDGET_EXCEEDED));
        assertTrue(alerts.stream().anyMatch(a -> a.getCategory() == Alert.AlertCategory.LICENSE_EXPIRED));
    }

    @Test
    void deveDispararAlertaDeFaturaAusenteSemAssumirCustoZero() {
        var billing = new BillingRequest(BillingFrequency.MONTHLY, LocalDate.of(2026, 9, 5), null, "invoice-2026-09");
        var request = request(BigDecimal.ZERO, new BigDecimal("10000.00"), "USD", LocalDate.of(2026, 10, 15), billing);

        List<Alert> alerts = alertService.evaluateAll(request, "tenant_test");

        assertEquals(1, alerts.size());
        assertEquals(Alert.AlertCategory.MISSING_INVOICE, alerts.get(0).getCategory());
        assertEquals("NOT_ZERO", alerts.get(0).getEvidence().get("costAssumption"));
    }

    @Test
    void naoDeveGerarAlertasNoCenarioSemViolacoes() {
        var billing = new BillingRequest(BillingFrequency.MONTHLY, LocalDate.of(2026, 9, 20), LocalDate.of(2026, 9, 14), "invoice-2026-09");
        var request = request(new BigDecimal("2000.00"), new BigDecimal("10000.00"), "USD", LocalDate.of(2026, 10, 15), billing);

        assertTrue(alertService.evaluateAll(request, "tenant_test").isEmpty());
    }

    @Test
    void deveAtualizarSeveridadeAoMigrarDeWarningParaCritical() {
        var existing = Alert.createOpenAlert(
                "tenant_test", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "acao", "BRL", "budget:2026-09", Map.of(), FIXED_CLOCK
        );
        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString()))
                .thenReturn(Optional.of(existing));

        var critical = alertService.evaluateAll(
                request(new BigDecimal("10500"), new BigDecimal("10000"), "BRL", LocalDate.of(2026, 10, 15), null),
                "tenant_test"
        );

        assertEquals(Alert.Severity.CRITICAL, critical.get(0).getSeverity());
        assertEquals("BRL", critical.get(0).getCurrency());
        assertEquals(FIXED_INSTANT, existing.getCreatedAt());
    }

    @Test
    void deveReabrirAlertaResolvidoQuandoCondicaoContinuarAtiva() {
        var existing = Alert.createOpenAlert(
                "tenant_test", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "acao", "BRL", "budget:2026-09", Map.of(), FIXED_CLOCK
        );
        existing.resolve(FIXED_CLOCK);
        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString()))
                .thenReturn(Optional.of(existing));

        var alerts = alertService.evaluateAll(
                request(new BigDecimal("9500"), new BigDecimal("10000"), "BRL", LocalDate.of(2026, 10, 15), null),
                "tenant_test"
        );

        assertEquals(Alert.AlertStatus.OPEN, alerts.get(0).getStatus());
        assertNull(alerts.get(0).getResolvedAt());
    }

    @Test
    void deveImpedirResolucaoPorOutroTenant() {
        var alert = Alert.createOpenAlert(
                "tenant-a", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "acao", "USD", "budget:2026-09", Map.of(), FIXED_CLOCK
        );
        Mockito.when(repository.findByAlertId(any())).thenReturn(Optional.of(alert));

        assertThrows(org.espm.implementaralertas.exception.TenantAccessDeniedException.class,
                () -> alertService.resolve("tenant-b", alert.getAlertId()));
        Mockito.verify(repository, Mockito.never()).save(any());
    }

    @Test
    void deveDispararFaturaQuandoUltimaFaturaNaoCobreDataEsperada() {
        var billing = new BillingRequest(BillingFrequency.MONTHLY, LocalDate.of(2026, 9, 5), LocalDate.of(2026, 8, 20), "invoice-2026-09");
        var request = request(BigDecimal.ZERO, new BigDecimal("10000"), "BRL", LocalDate.of(2026, 10, 15), billing);

        var alerts = alertService.evaluateAll(request, "tenant_test");

        assertEquals(1, alerts.size());
        assertEquals(Alert.AlertCategory.MISSING_INVOICE, alerts.get(0).getCategory());
    }

    @Test
    void deveManterChavesDeDeduplicacaoDistintasParaReferenciasDistintas() {
        String first = Alert.deduplicationKeyFor(
                "tenant_test", "2026-09", Alert.AlertCategory.MISSING_INVOICE, "invoice-1");
        String second = Alert.deduplicationKeyFor(
                "tenant_test", "2026-09", Alert.AlertCategory.MISSING_INVOICE, "invoice-2");

        assertNotEquals(first, second);
    }

    @Test
    void deveRespeitarFronteirasDeOrcamento() {
        var warning = alertService.evaluateAll(request(new BigDecimal("8000"), new BigDecimal("10000"), "USD", LocalDate.of(2026, 10, 15), null), "tenant_test");
        assertEquals(Alert.Severity.WARNING, warning.get(0).getSeverity());

        Mockito.reset(repository, persistenceService);
        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString())).thenReturn(Optional.empty());
        Mockito.when(persistenceService.create(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));
        var critical = alertService.evaluateAll(request(new BigDecimal("10000"), new BigDecimal("10000"), "USD", LocalDate.of(2026, 10, 15), null), "tenant_test");
        assertEquals(Alert.Severity.CRITICAL, critical.get(0).getSeverity());
    }
    @Test
    void deveManterMesmaIdentidadeDoAlertaDeLicencaAoMudarDataDeVencimentoNoMesmoPeriodo() {
        var existing = Alert.createOpenAlert(
                "tenant_test", "2026-09", Alert.AlertCategory.LICENSE_EXPIRED, Alert.Severity.WARNING,
                "causa", "acao", "BRL", "license:2026-09", Map.of("expirationDate", "2026-09-20"), FIXED_CLOCK
        );
        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString()))
                .thenReturn(Optional.of(existing));

        var alerts = alertService.evaluateAll(
                request(BigDecimal.ZERO, new BigDecimal("10000"), "BRL", TODAY().plusDays(1), null),
                "tenant_test"
        );

        assertEquals(1, alerts.size());
        assertSame(existing, alerts.get(0));
        assertEquals("license:2026-09", alerts.get(0).getSourceReference());
    }

    private LocalDate TODAY() {
        return LocalDate.of(2026, 9, 15);
    }

    @Test
    void deveRecuperarAlertaExistenteQuandoInsercaoConcorrenteViolarUnicidade() {
        var existing = Alert.createOpenAlert(
                "tenant_test", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa antiga", "acao antiga", "BRL", "budget:2026-09", Map.of(), FIXED_CLOCK
        );
        Mockito.when(repository.findByTenantIdAndDeduplicationKey(anyString(), anyString()))
                .thenReturn(Optional.empty(), Optional.of(existing));
        Mockito.when(persistenceService.create(any(Alert.class)))
                .thenThrow(new DataIntegrityViolationException("uk_alert_deduplication_key"));

        var alerts = alertService.evaluateAll(
                request(new BigDecimal("10000"), new BigDecimal("10000"), "BRL", LocalDate.of(2026, 10, 15), null),
                "tenant_test"
        );

        assertEquals(1, alerts.size());
        assertSame(existing, alerts.get(0));
        assertEquals(Alert.Severity.CRITICAL, existing.getSeverity());
    }

}
