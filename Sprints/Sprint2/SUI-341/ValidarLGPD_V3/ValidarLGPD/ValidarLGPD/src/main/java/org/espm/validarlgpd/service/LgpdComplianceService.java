package org.espm.validarlgpd.service;

import org.espm.validarlgpd.domain.*;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional(readOnly = true)
    public LgpdChecklistResult evaluate(Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        List<String> violations = new ArrayList<>();
        List<String> pendingRisks = new ArrayList<>();
        List<String> conformities = new ArrayList<>();

        for (InventoryDefinition definition : inventoryService.all()) {
            String ref = definition.tableName() + "." + definition.fieldName();

            if (definition.purpose() == null || definition.purpose().isBlank()) {
                violations.add("Finalidade ausente no inventário -> " + ref);
            }
            if (!definition.necessary()) {
                violations.add("Necessidade não justificada no inventário -> " + ref);
            }
            if (definition.retentionPolicy() == null || definition.retentionPolicy().isBlank()) {
                violations.add("Retenção ausente no inventário -> " + ref);
            }
            if (definition.presentInLogs() && !definition.necessary()) {
                violations.add("Dado presente em logs sem necessidade documentada -> " + ref);
            }
            if (definition.exported() && (definition.risk() == null || definition.risk().isBlank())) {
                violations.add("Exportação sem risco documentado -> " + ref);
            }

            var activeDecision = riskDecisionRepository
                    .findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                            tenantId, definition.tableName(), definition.fieldName(), DecisionStatus.ACTIVE);

            if (definition.risk() != null && !definition.risk().isBlank()) {
                if (activeDecision.isPresent()) {
                    conformities.add("Risco formalizado para " + ref + " em " + activeDecision.get().getMigrationReference());
                } else {
                    pendingRisks.add("Risco identificado e ainda não formalizado -> " + ref);
                }
            } else {
                conformities.add("Campo conforme com inventário -> " + ref);
            }
        }

        ComplianceStatus status = !violations.isEmpty()
                ? ComplianceStatus.NAO_CONFORME
                : !pendingRisks.isEmpty() ? ComplianceStatus.PENDENTE_DE_ACEITE : ComplianceStatus.CONFORME;

        return new LgpdChecklistResult(
                status,
                status == ComplianceStatus.CONFORME,
                inventoryService.version(),
                tenantId,
                List.copyOf(violations),
                List.copyOf(pendingRisks),
                List.copyOf(conformities),
                inventoryService.all().size());
    }

    @Transactional
    public RiskDecision acceptRisk(RiskDecisionRequest request, Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        String userId = requiredClaim(jwt, "sub");

        InventoryDefinition definition = inventoryService.find(request.tableName(), request.fieldName());
        if (definition == null) {
            throw new IllegalArgumentException("Campo não existe no inventário oficial");
        }
        if (definition.risk() == null || definition.risk().isBlank()) {
            throw new IllegalArgumentException("O campo selecionado não possui risco pendente no inventário");
        }
        if (definition.migrationReference() == null ||
                !definition.migrationReference().equals(request.migrationReference())) {
            throw new IllegalArgumentException("Referência de migration incompatível com o inventário");
        }
        if ((request.jiraReference() == null || request.jiraReference().isBlank()) &&
                (request.adrReference() == null || request.adrReference().isBlank())) {
            throw new IllegalArgumentException("Informe uma referência Jira ou ADR para a decisão de risco");
        }

        riskDecisionRepository
                .findFirstByTenantIdAndTableNameAndFieldNameAndStatusOrderByDecidedAtDesc(
                        tenantId, definition.tableName(), definition.fieldName(), DecisionStatus.ACTIVE)
                .ifPresent(existing -> { throw new IllegalStateException("Já existe um aceite ativo para este risco"); });

        return riskDecisionRepository.save(RiskDecision.active(
                tenantId,
                definition.tableName(),
                definition.fieldName(),
                inventoryService.version(),
                definition.migrationReference(),
                userId,
                request.justification(),
                request.jiraReference(),
                request.adrReference(),
                Instant.now()));
    }

    @Transactional
    public RiskDecision revokeRisk(Long id, Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        String userId = requiredClaim(jwt, "sub");
        RiskDecision decision = riskDecisionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Decisão de risco não encontrada"));
        if (!decision.getTenantId().equals(tenantId)) {
            throw new IllegalArgumentException("Decisão de outro tenant");
        }
        if (decision.getStatus() == DecisionStatus.REVOKED) return decision;
        decision.revoke(userId, Instant.now());
        return decision;
    }

    private static String requiredClaim(Jwt jwt, String claim) {
        String value = jwt.getClaimAsString(claim);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("JWT sem claim obrigatório: " + claim);
        }
        return value;
    }
}
