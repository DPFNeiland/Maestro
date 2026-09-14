package org.espm.implementaralertas.strategy;

import org.espm.implementaralertas.domain.Alert;

import java.util.Map;

public record AlertCandidate(
        Alert.AlertCategory category,
        Alert.Severity severity,
        String cause,
        String recommendedAction,
        String currency,
        String sourceReference,
        Map<String, String> evidence
) {
}
