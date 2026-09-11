package org.espm.consolidarcusto_finopsia.service;

import org.espm.consolidarcusto_finopsia.domain.CostParcel;
import org.espm.consolidarcusto_finopsia.domain.ConsolidationResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CostConsolidationService {

    private static final List<String> MANDATORY_SOURCES = List.of("BILLING", "LICENSE", "GATEWAY");

    public ConsolidationResult consolidate(List<CostParcel> parcels, String period) {
        List<String> missingWarnings = new ArrayList<>();
        List<CostParcel> validParcels = new ArrayList<>();

        BigDecimal billingTotal = BigDecimal.ZERO;
        BigDecimal licenseTotal = BigDecimal.ZERO;
        BigDecimal gatewayTotal = BigDecimal.ZERO;

        // Validação de fontes obrigatórias (não assume zero, sinaliza incompletude)
        for (String mandatory : MANDATORY_SOURCES) {
            boolean found = parcels.stream()
                    .anyMatch(p -> p.sourceType().equalsIgnoreCase(mandatory) && p.available());
            if (!found) {
                missingWarnings.add("Fonte obrigatória ausente ou indisponível: " + mandatory);
            }
        }

        boolean completeCoverage = missingWarnings.isEmpty();

        for (CostParcel p : parcels) {
            if (!p.available()) {
                continue;
            }
            validParcels.add(p);
            BigDecimal val = p.normalizedValue() != null ? p.normalizedValue() : BigDecimal.ZERO;

            switch (p.sourceType().toUpperCase()) {
                case "BILLING" -> billingTotal = billingTotal.add(val);
                case "LICENSE" -> licenseTotal = licenseTotal.add(val);
                case "GATEWAY" -> gatewayTotal = gatewayTotal.add(val);
            }
        }

        // Fórmula do Custo Total de IA
        BigDecimal totalCost = billingTotal.add(licenseTotal).add(gatewayTotal);

        // Reconciliação de totais
        BigDecimal calculatedSum = billingTotal.add(licenseTotal).add(gatewayTotal);
        boolean reconciled = totalCost.compareTo(calculatedSum) == 0;

        return new ConsolidationResult(
                totalCost,
                billingTotal,
                licenseTotal,
                gatewayTotal,
                validParcels,
                completeCoverage,
                missingWarnings,
                reconciled
        );
    }
}