package org.espm.pipelinequalidadetenant.service;

import org.espm.pipelinequalidadetenant.domain.IngestionInput;
import org.espm.pipelinequalidadetenant.domain.IngestionResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PipelineService {

    public IngestionResult processBatch(List<IngestionInput> records) {
        int accepted = 0;
        int rejected = 0;
        int corrected = 0;
        int pending = 0;
        List<String> reasons = new ArrayList<>();
        List<String> auditLogs = new ArrayList<>();

        for (IngestionInput r : records) {
            // Regra: Referência a entidade de outro tenant é rejeitada
            if (!r.tenantId().equals(r.authenticatedTenantId())) {
                rejected++;
                reasons.add("Registro " + r.recordId() + ": Rejeitado por violação de Tenant (Cross-tenant detectado)");
                continue;
            }

            // Regra: Registro com FK inexistente é rejeitado com motivo explícito
            if (!r.foreignKeyExists()) {
                rejected++;
                reasons.add("Registro " + r.recordId() + ": Rejeitado por FK inexistente");
                continue;
            }

            // Regra: Campo obrigatório ausente gera rejeição
            if (r.missingRequiredField()) {
                rejected++;
                reasons.add("Registro " + r.recordId() + ": Rejeitado por campo obrigatório ausente");
                continue;
            }

            // Regra: Normalização determinística de campos textuais
            String normalizedText = r.textValue() != null ? r.textValue().trim().toUpperCase() : "";
            boolean textCorrected = !normalizedText.equals(r.textValue());
            if (textCorrected) {
                corrected++;
                auditLogs.add("Registro " + r.recordId() + ": Campo textual normalizado de '" + r.textValue() + "' para '" + normalizedText + "'");
            }

            // Regra: Diferencia dado ausente de valor zero legítimo
            if (r.numericValue() == null && !r.isZeroValue()) {
                pending++;
                auditLogs.add("Registro " + r.recordId() + ": Marcado como pendência (Dado ausente, valor numérico nulo)");
                continue;
            }

            // Registro aceito com sucesso
            accepted++;
            auditLogs.add("Registro " + r.recordId() + ": Aceito com sucesso no tenant " + r.tenantId());
        }

        return new IngestionResult(accepted, rejected, corrected, pending, reasons, auditLogs);
    }
}