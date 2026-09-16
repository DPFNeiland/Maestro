package org.espm.consolidarcusto_finopsia.service;

import org.espm.consolidarcusto_finopsia.domain.*;
import org.espm.consolidarcusto_finopsia.integration.ExchangeRateProvider;
import org.espm.consolidarcusto_finopsia.integration.IndependentExpectedTotalProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CostConsolidationService {
    private static final String BASE_CURRENCY = "USD";

    private final ExchangeRateProvider exchangeRateProvider;
    private final IndependentExpectedTotalProvider expectedTotalProvider;

    public CostConsolidationService(ExchangeRateProvider exchangeRateProvider,
                                    IndependentExpectedTotalProvider expectedTotalProvider) {
        this.exchangeRateProvider = exchangeRateProvider;
        this.expectedTotalProvider = expectedTotalProvider;
    }

    public ConsolidationResult consolidate(List<CostParcel> parcels, String authenticatedTenant, String period) {
        if (parcels == null) throw new IllegalArgumentException("Lista de parcelas obrigatória");
        validateTenantAndPeriod(authenticatedTenant, period);

        Map<FinOpsGroupingKey, BigDecimal> grouped = new HashMap<>();
        Map<String, ExchangeRate> rates = new HashMap<>();
        List<String> missing = new ArrayList<>();
        List<String> rejected = new ArrayList<>();
        List<String> audit = new ArrayList<>();
        Set<String> seenParcelIds = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CostParcel parcel : parcels) {
            try {
                validateParcel(parcel, authenticatedTenant, period);
                if (!seenParcelIds.add(parcel.parcelId())) {
                    throw new IllegalArgumentException("parcelId duplicado: " + parcel.parcelId());
                }

                if (parcel.originalAmount() == null) {
                    missing.add(parcel.parcelId());
                    audit.add("Fonte ausente para parcela " + parcel.parcelId() + "; não convertida para zero.");
                    continue;
                }

                ExchangeRate rate = exchangeRateProvider.getRate(parcel.originalCurrency(), BASE_CURRENCY);
                rates.putIfAbsent(parcel.originalCurrency().trim().toUpperCase(Locale.ROOT), rate);
                BigDecimal converted = parcel.originalAmount().multiply(rate.rate());

                String groupingTool = parcel.toolOrModel().trim();
                FinOpsGroupingKey key = new FinOpsGroupingKey(period, authenticatedTenant,
                        parcel.department().trim(), groupingTool);
                grouped.merge(key, converted, BigDecimal::add);
                total = total.add(converted);
                audit.add("Processada parcela " + parcel.parcelId() + " com taxa " + rate.rate() + " de " + rate.source() + ".");
            } catch (RuntimeException ex) {
                rejected.add(parcel == null ? "null" : safeId(parcel.parcelId(), ex.getMessage()));
            }
        }

        ConsolidationStatus status = rejected.isEmpty() && missing.isEmpty()
                ? ConsolidationStatus.COMPLETE
                : (grouped.isEmpty() ? ConsolidationStatus.INVALID : ConsolidationStatus.PARTIAL);

        BigDecimal independentTotal = null;
        boolean reconciled = false;
        if (status != ConsolidationStatus.INVALID) {
            independentTotal = expectedTotalProvider.getExpectedTotal(authenticatedTenant, period);
            if (independentTotal == null || independentTotal.signum() < 0) {
                throw new IllegalStateException("Total independente inválido retornado pela fonte de reconciliação");
            }
            reconciled = rejected.isEmpty() && missing.isEmpty() && total.compareTo(independentTotal) == 0;
        }

        return new ConsolidationResult(grouped, total, independentTotal, reconciled, status,
                List.copyOf(missing), List.copyOf(rejected), List.copyOf(audit), Map.copyOf(rates));
    }

    private void validateParcel(CostParcel parcel, String tenant, String period) {
        if (parcel == null) throw new IllegalArgumentException("Parcela obrigatória");
        if (!tenant.equals(parcel.tenantId())) throw new IllegalArgumentException("Parcela pertence a outro tenant");
        if (parcel.parcelId() == null || parcel.parcelId().isBlank()) throw new IllegalArgumentException("parcelId obrigatório");
        if (parcel.department() == null || parcel.department().isBlank()) throw new IllegalArgumentException("department obrigatório");
        if (parcel.toolOrModel() == null || parcel.toolOrModel().isBlank()) throw new IllegalArgumentException("toolOrModel obrigatório");
        if (parcel.componentType() == null) throw new IllegalArgumentException("componentType obrigatório");
        if (parcel.originalAmount() != null && parcel.originalAmount().signum() < 0) throw new IllegalArgumentException("originalAmount não pode ser negativo");
        if (parcel.originalCurrency() == null || parcel.originalCurrency().isBlank()) throw new IllegalArgumentException("originalCurrency obrigatório");
        if (period.isBlank()) throw new IllegalArgumentException("period obrigatório");
    }

    private static void validateTenantAndPeriod(String tenant, String period) {
        if (tenant == null || tenant.isBlank()) throw new IllegalArgumentException("Tenant não autenticado");
        if (period == null || !period.matches("\\d{4}-(0[1-9]|1[0-2])")) throw new IllegalArgumentException("period deve estar no formato YYYY-MM");
    }

    private static String safeId(String id, String reason) {
        return "Parcela " + (id == null || id.isBlank() ? "[sem-id]" : id) + ": " + reason;
    }
}
