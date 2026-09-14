package org.espm.validarlgpd.service;

import org.espm.validarlgpd.domain.*;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class LgpdComplianceService {
    private final LgpdInventoryService inventoryService;
    private final RiskDecisionRepository riskDecisionRepository;

    public LgpdComplianceService(LgpdInventoryService inventoryService, RiskDecisionRepository riskDecisionRepository) {
        this.inventoryService = inventoryService;
        this.riskDecisionRepository = riskDecisionRepository;
    }

    public LgpdChecklistResult evaluate(List<PersonalDataRecord> records, Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        String userId = requiredClaim(jwt, "sub");

        List<String> violations = new ArrayList<>();
        List<String> pendingRisks = new ArrayList<>();
        List<String> conformities = new ArrayList<>();

        for (PersonalDataRecord request : records) {
            InventoryDefinition definition = inventoryService.find(request.tableName(), request.fieldName());
            if (definition == null) {
                violations.add("Campo fora do inventário permitido -> " + request.tableName() + "." + request.fieldName());
                continue;
            }

            var decision = riskDecisionRepository
                    .findFirstByTenantIdAndTableNameAndFieldNameOrderByDecidedAtDesc(
                            tenantId, request.tableName(), request.fieldName());

            boolean acceptedRisk = decision.isPresent();
            boolean hasOwner = request.riskOwner() != null && !request.riskOwner().isBlank();
            boolean hasJustification = request.riskJustification() != null && !request.riskJustification().isBlank();

            if (definition.purpose() == null || definition.purpose().isBlank()) {
                violations.add("Finalidade ausente no inventário -> " + request.fieldName());
                continue;
            }
            if (!definition.necessary()) {
                violations.add("Necessidade não justificada no inventário -> " + request.fieldName());
            }
            if (definition.retentionPolicy() == null || definition.retentionPolicy().isBlank()) {
                violations.add("Retenção ausente no inventário -> " + request.fieldName());
            }
            if (definition.presentInLogs() && !definition.necessary()) {
                violations.add("Dado presente em logs sem necessidade documentada -> " + request.fieldName());
            }
            if (definition.exported() && definition.risk() == null) {
                violations.add("Exportação sem risco documentado -> " + request.fieldName());
            }

            if (request.requestRiskAcceptance()) {
                if (!hasOwner || !hasJustification || isBlank(request.jiraReference(), request.adrReference())) {
                    pendingRisks.add("Aceite de risco pendente de responsável, justificativa e referência Jira/ADR -> " + request.fieldName());
                } else if (!acceptedRisk) {
                    riskDecisionRepository.save(new RiskDecision(
                            tenantId,
                            request.tableName(),
                            request.fieldName(),
                            request.riskOwner(),
                            request.riskJustification(),
                            request.jiraReference(),
                            request.adrReference(),
                            Instant.now()));
                    acceptedRisk = true;
                }
            }

            if (definition.risk() != null && !definition.risk().isBlank() && !acceptedRisk &&
                    (definition.presentInLogs() || definition.exported())) {
                pendingRisks.add("Risco identificado e ainda não formalizado -> " + request.fieldName());
            }

            if (!definition.presentInLogs() && !definition.exported() && definition.necessary()) {
                conformities.add("Campo conforme com inventário -> " + request.fieldName());
            }
        }

        ComplianceStatus status = !violations.isEmpty()
                ? ComplianceStatus.NAO_CONFORME
                : !pendingRisks.isEmpty() ? ComplianceStatus.PENDENTE_DE_ACEITE : ComplianceStatus.CONFORME;

        return new LgpdChecklistResult(
                status,
                status == ComplianceStatus.CONFORME,
                inventoryService.version(),
                List.copyOf(violations),
                List.copyOf(pendingRisks),
                List.copyOf(conformities),
                records.size());
    }

    private static boolean isBlank(String... values) {
        for (String value : values) if (value != null && !value.isBlank()) return false;
        return true;
    }

    private static String requiredClaim(Jwt jwt, String claim) {
        String value = jwt.getClaimAsString(claim);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("JWT sem claim obrigatório: " + claim);
        return value;
    }
}
