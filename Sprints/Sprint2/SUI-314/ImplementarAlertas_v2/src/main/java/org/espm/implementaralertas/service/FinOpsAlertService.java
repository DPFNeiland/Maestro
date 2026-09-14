package org.espm.implementaralertas.service;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.BillingInfo;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.espm.implementaralertas.dto.AlertEvaluationRequest;
import org.espm.implementaralertas.dto.BillingRequest;
import org.espm.implementaralertas.repository.AlertRepository;
import org.espm.implementaralertas.strategy.AlertCandidate;
import org.espm.implementaralertas.strategy.FinOpsAlertStrategy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class FinOpsAlertService {

    private final List<FinOpsAlertStrategy> strategies;
    private final AlertRepository alertRepository;

    public FinOpsAlertService(List<FinOpsAlertStrategy> strategies, AlertRepository alertRepository) {
        this.strategies = strategies;
        this.alertRepository = alertRepository;
    }

    @Transactional
    public List<Alert> evaluateAll(AlertEvaluationRequest request, String tenantId) {
        TenantFinOpsContext context = toContext(request, tenantId);
        List<Alert> persisted = new ArrayList<>();

        for (FinOpsAlertStrategy strategy : strategies) {
            strategy.evaluate(context)
                    .map(candidate -> persistIfNew(context, candidate))
                    .ifPresent(persisted::add);
        }

        return persisted.stream()
                .sorted(Comparator.comparing(Alert::getCategory))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Alert> history(String tenantId, String period) {
        if (period == null || period.isBlank()) {
            return alertRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
        }
        return alertRepository.findByTenantIdAndPeriodOrderByCreatedAtDesc(tenantId, period);
    }

    @Transactional
    public Alert resolve(String tenantId, java.util.UUID alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alerta não encontrado"));

        if (!tenantId.equals(alert.getTenantId())) {
            throw new IllegalArgumentException("Alerta não pertence ao tenant autenticado");
        }

        alert.resolve();
        return alertRepository.save(alert);
    }

    private Alert persistIfNew(TenantFinOpsContext context, AlertCandidate candidate) {
        String deduplicationKey = String.join("|", context.tenantId(), context.period(), candidate.category().name(), candidate.sourceReference());
        return alertRepository.findByTenantIdAndDeduplicationKey(context.tenantId(), deduplicationKey)
                .orElseGet(() -> saveNewAlert(context, candidate));
    }

    private Alert saveNewAlert(TenantFinOpsContext context, AlertCandidate candidate) {
        Alert alert = Alert.createOpenAlert(
                context.tenantId(),
                context.period(),
                candidate.category(),
                candidate.severity(),
                candidate.cause(),
                candidate.recommendedAction(),
                candidate.currency(),
                candidate.sourceReference(),
                candidate.evidence()
        );

        try {
            return alertRepository.saveAndFlush(alert);
        } catch (DataIntegrityViolationException ex) {
            return alertRepository.findByTenantIdAndDeduplicationKey(context.tenantId(), alert.getDeduplicationKey())
                    .orElseThrow(() -> ex);
        }
    }

    private TenantFinOpsContext toContext(AlertEvaluationRequest request, String tenantId) {
        BillingRequest billing = request.billing();
        BillingInfo billingInfo = billing == null ? null : new BillingInfo(
                billing.frequency(),
                billing.expectedInvoiceDate(),
                billing.lastInvoiceDate(),
                billing.sourceReference()
        );
        return new TenantFinOpsContext(
                tenantId,
                request.period(),
                request.currentSpend(),
                request.budgetLimit(),
                request.currency().toUpperCase(java.util.Locale.ROOT),
                request.licenseExpirationDate(),
                billingInfo
        );
    }
}
