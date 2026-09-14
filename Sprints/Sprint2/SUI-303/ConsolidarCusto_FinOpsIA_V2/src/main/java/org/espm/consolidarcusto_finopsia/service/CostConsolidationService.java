package org.espm.consolidarcusto_finopsia.service;

import org.espm.consolidarcusto_finopsia.domain.ConsolidationResult;
import org.espm.consolidarcusto_finopsia.domain.CostParcel;
import org.espm.consolidarcusto_finopsia.domain.FinOpsGroupingKey;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CostConsolidationService {

    // Simula o contrato do SUI-127 para conversão rastreável
    private BigDecimal convertToDefaultCurrency(BigDecimal amount, String currency) {
        if (amount == null) return null;
        // Exemplo fixo: BRL para USD, ou retorno direto se já for USD
        return currency.equalsIgnoreCase("USD") ? amount : amount.multiply(new BigDecimal("0.20"));
    }

    public ConsolidationResult consolidate(List<CostParcel> parcels, String authenticatedTenant, String period, BigDecimal independentExpectedTotal) {
        Map<FinOpsGroupingKey, BigDecimal> groupedCosts = new HashMap<>();
        List<String> missingSources = new ArrayList<>();
        List<String> auditLogs = new ArrayList<>();
        BigDecimal calculatedTotal = BigDecimal.ZERO;

        for (CostParcel parcel : parcels) {
            // 1. Isolamento entre tenants
            if (!parcel.tenantId().equals(authenticatedTenant)) {
                auditLogs.add("Rejeitado: Parcela " + parcel.parcelId() + " pertence a outro tenant.");
                continue;
            }

            // 2. Chave de agrupamento (separando LICENSE explicitamente se necessário pela ferramenta)
            String toolAggregator = parcel.componentType().equals("LICENSE") ? "FIXED_LICENSE" : parcel.toolOrModel();
            FinOpsGroupingKey key = new FinOpsGroupingKey(period, parcel.tenantId(), parcel.department(), toolAggregator);

            // 3. Diferenciação rigorosa entre Ausência e Zero
            if (parcel.originalAmount() == null) {
                missingSources.add("Parcela " + parcel.parcelId() + " (" + parcel.componentType() + ") indisponível na fonte.");
                auditLogs.add("Alerta: Fonte ausente para " + key + ". Não convertido para zero.");
                continue; // Pula a soma, mantém a fonte como ausente
            }

            // 4. Conversão Cambial Rastreável
            BigDecimal convertedAmount = convertToDefaultCurrency(parcel.originalAmount(), parcel.originalCurrency());

            // Consolidação
            groupedCosts.put(key, groupedCosts.getOrDefault(key, BigDecimal.ZERO).add(convertedAmount));
            calculatedTotal = calculatedTotal.add(convertedAmount);
            auditLogs.add("Processado: Parcela " + parcel.parcelId() + " convertida e agrupada.");
        }

        // 5. Reconciliação independente
        boolean isReconciled = independentExpectedTotal != null && calculatedTotal.compareTo(independentExpectedTotal) == 0;

        return new ConsolidationResult(groupedCosts, calculatedTotal, isReconciled, missingSources, auditLogs);
    }
}