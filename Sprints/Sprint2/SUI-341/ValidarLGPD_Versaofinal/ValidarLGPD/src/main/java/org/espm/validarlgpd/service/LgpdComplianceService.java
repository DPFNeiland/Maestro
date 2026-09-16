package org.espm.validarlgpd.service;

import org.espm.validarlgpd.domain.*;
import org.espm.validarlgpd.repository.RiskDecisionRepository;
import org.espm.validarlgpd.security.InvalidJwtClaimException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LgpdComplianceService {
    private final LgpdInventoryService inventoryService;
    private final LgpdSchemaContractService schemaContractService;
    private final RiskDecisionRepository riskDecisionRepository;

    public LgpdComplianceService(LgpdInventoryService inventoryService,
                                 LgpdSchemaContractService schemaContractService,
                                 RiskDecisionRepository riskDecisionRepository) {
        this.inventoryService = inventoryService;
        this.schemaContractService = schemaContractService;
        this.riskDecisionRepository = riskDecisionRepository;
    }

    @Transactional(readOnly = true)
    public LgpdChecklistResult evaluate(Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        List<InventoryDefinition> inventory = inventoryService.all();
        List<String> violations = new ArrayList<>();
        List<String> pendingRisks = new ArrayList<>();
        List<String> conformities = new ArrayList<>();

        Set<String> inventoryFields = inventory.stream()
                .map(item -> LgpdSchemaContractService.normalize(item.tableName()) + "." +
                             LgpdSchemaContractService.normalize(item.fieldName()))
                .collect(Collectors.toSet());

        if (!schemaContractService.hasAuthoritativeSource()) {
            violations.add("Evidência do schema/migrations reais indisponível; conformidade não pode ser declarada");
        } else if (!schemaContractService.matches(inventoryFields)) {
            Set<String> missingFromInventory = new java.util.TreeSet<>(schemaContractService.fields());
            missingFromInventory.removeAll(inventoryFields);
            Set<String> extraInInventory = new java.util.TreeSet<>(inventoryFields);
            extraInInventory.removeAll(schemaContractService.fields());
            violations.add("Inventário divergente do schema real; faltando no inventário: " + missingFromInventory
                    + "; excedentes no inventário: " + extraInInventory);
        }

        for (InventoryDefinition definition : inventory) {
            String ref = definition.tableName() + "." + definition.fieldName();
            boolean fieldViolation = false;

            if (definition.purpose() == null || definition.purpose().isBlank()) {
                violations.add("Finalidade ausente no inventário -> " + ref);
                fieldViolation = true;
            }
            if (!definition.necessary()) {
                violations.add("Necessidade não justificada no inventário -> " + ref);
                fieldViolation = true;
            }
            if (definition.retentionPolicy() == null || definition.retentionPolicy().isBlank()) {
                violations.add("Retenção ausente no inventário -> " + ref);
                fieldViolation = true;
            }
            if (definition.presentInLogs() && !definition.necessary()) {
                violations.add("Dado presente em logs sem necessidade documentada -> " + ref);
                fieldViolation = true;
            }
            if (definition.exported() && (definition.risk() == null || definition.risk().isBlank())) {
                violations.add("Exportação sem risco documentado -> " + ref);
                fieldViolation = true;
            }

            var activeDecision = riskDecisionRepository
                    .findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                            tenantId, definition.tableName(), definition.fieldName(), inventoryService.version(), DecisionStatus.ACTIVE);

            if (definition.risk() != null && !definition.risk().isBlank()) {
                boolean decisionMatchesCurrentEvidence = activeDecision.isPresent()
                        && activeDecision.get().getInventorySha256().equals(inventoryService.sha256())
                        && activeDecision.get().getSchemaSha256().equals(schemaContractService.sha256());
                if (decisionMatchesCurrentEvidence && !fieldViolation && schemaContractService.hasAuthoritativeSource()) {
                    conformities.add("Risco formalizado para " + ref + " em " + activeDecision.get().getMigrationReference());
                } else {
                    pendingRisks.add("Risco identificado e ainda não formalizado para a evidência atual -> " + ref);
                }
            } else if (!fieldViolation && schemaContractService.hasAuthoritativeSource()) {
                conformities.add("Campo conforme com inventário -> " + ref);
            }
        }

        ComplianceStatus status = !violations.isEmpty()
                ? ComplianceStatus.NAO_CONFORME
                : !pendingRisks.isEmpty() ? ComplianceStatus.PENDENTE_DE_ACEITE : ComplianceStatus.CONFORME;

        return new LgpdChecklistResult(status, status == ComplianceStatus.CONFORME, inventoryService.version(),
                inventoryService.sha256(), schemaContractService.sha256(),
                List.copyOf(violations), List.copyOf(pendingRisks), List.copyOf(conformities), inventory.size());
    }

    @Transactional
    public RiskDecision acceptRisk(RiskDecisionRequest request, Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        String userId = requiredClaim(jwt, "sub");

        InventoryDefinition definition = inventoryService.find(request.tableName(), request.fieldName());
        if (definition == null) {
            throw new IllegalArgumentException("Campo não existe no inventário oficial");
        }
        if (!schemaContractService.hasAuthoritativeSource()) {
            throw new IllegalStateException("Aceite de risco bloqueado: não há evidência do schema/migration real");
        }
        if (definition.risk() == null || definition.risk().isBlank()) {
            throw new IllegalArgumentException("O campo selecionado não possui risco pendente no inventário");
        }
        if (definition.migrationReference() == null || definition.migrationReference().isBlank()
                || definition.migrationReference().equalsIgnoreCase("NOT_PROVIDED_IN_SOURCE_ZIP")) {
            throw new IllegalStateException("Aceite de risco bloqueado: migration real não informada no inventário");
        }
        if (!definition.migrationReference().equals(request.migrationReference())) {
            throw new IllegalArgumentException("Referência de migration incompatível com o inventário");
        }
        if ((request.jiraReference() == null || request.jiraReference().isBlank())
                && (request.adrReference() == null || request.adrReference().isBlank())) {
            throw new IllegalArgumentException("Informe uma referência Jira ou ADR para a decisão de risco");
        }

        var existing = riskDecisionRepository
                .findFirstByTenantIdAndTableNameAndFieldNameAndInventoryVersionAndStatusOrderByDecidedAtDesc(
                        tenantId, definition.tableName(), definition.fieldName(), inventoryService.version(), DecisionStatus.ACTIVE);
        if (existing.isPresent()) {
            throw new IllegalStateException("Já existe um aceite ativo para este risco nesta versão do inventário");
        }

        try {
            return riskDecisionRepository.save(RiskDecision.active(
                    tenantId, definition.tableName(), definition.fieldName(), inventoryService.version(),
                    definition.migrationReference(), inventoryService.sha256(), schemaContractService.sha256(),
                    userId, request.justification(), request.jiraReference(),
                    request.adrReference(), Instant.now()));
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("Já existe um aceite ativo para este risco nesta versão do inventário", ex);
        }
    }

    @Transactional
    public RiskDecision revokeRisk(Long id, Jwt jwt) {
        String tenantId = requiredClaim(jwt, "tenant_id");
        String userId = requiredClaim(jwt, "sub");
        RiskDecision decision = riskDecisionRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Decisão de risco não encontrada"));
        if (decision.getStatus() == DecisionStatus.REVOKED) return decision;
        decision.revoke(userId, Instant.now());
        return decision;
    }

    private static String requiredClaim(Jwt jwt, String claim) {
        String value = jwt == null ? null : jwt.getClaimAsString(claim);
        if (value == null || value.isBlank()) {
            throw new InvalidJwtClaimException("JWT sem claim obrigatório: " + claim);
        }
        return value.trim();
    }
}
