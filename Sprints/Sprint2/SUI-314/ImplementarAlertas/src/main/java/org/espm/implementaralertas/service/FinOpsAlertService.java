package org.espm.implementaralertas.service;

import org.espm.implementaralertas.domain.Alert;
import org.espm.implementaralertas.domain.TenantFinOpsContext;
import org.espm.implementaralertas.strategy.FinOpsAlertStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FinOpsAlertService {

    private final List<FinOpsAlertStrategy> strategies;

    // O Spring injeta automaticamente todas as implementações de FinOpsAlertStrategy
    public FinOpsAlertService(List<FinOpsAlertStrategy> strategies) {
        this.strategies = strategies;
    }

    public List<Alert> evaluateAll(TenantFinOpsContext context) {
        return strategies.stream()
                .map(strategy -> strategy.evaluate(context))
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
    }
}