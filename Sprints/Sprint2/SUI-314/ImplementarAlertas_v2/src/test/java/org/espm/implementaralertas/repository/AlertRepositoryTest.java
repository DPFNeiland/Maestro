package org.espm.implementaralertas.repository;

import org.espm.implementaralertas.domain.Alert;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AlertRepositoryTest {

    @Autowired
    private AlertRepository repository;

    @Test
    void devePersistirEConsultarHistoricoComDatas() {
        Alert alert = Alert.createOpenAlert(
                "tenant-a", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "ação", "USD", "budget:2026-09", Map.of("usagePercentage", "85")
        );
        Alert saved = repository.saveAndFlush(alert);
        assertNotNull(saved.getCreatedAt());
        assertNull(saved.getResolvedAt());

        saved.resolve();
        repository.saveAndFlush(saved);

        Alert resolved = repository.findById(saved.getAlertId()).orElseThrow();
        assertNotNull(resolved.getCreatedAt());
        assertNotNull(resolved.getResolvedAt());
        assertEquals(Alert.AlertStatus.RESOLVED, resolved.getStatus());
    }

    @Test
    void deveManterDeduplicacaoPorChave() {
        Alert first = Alert.createOpenAlert(
                "tenant-a", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "ação", "USD", "budget:2026-09", Map.of()
        );
        Alert second = Alert.createOpenAlert(
                "tenant-a", "2026-09", Alert.AlertCategory.BUDGET_EXCEEDED, Alert.Severity.WARNING,
                "causa", "ação", "USD", "budget:2026-09", Map.of()
        );

        repository.saveAndFlush(first);
        assertThrows(Exception.class, () -> repository.saveAndFlush(second));
    }
}
