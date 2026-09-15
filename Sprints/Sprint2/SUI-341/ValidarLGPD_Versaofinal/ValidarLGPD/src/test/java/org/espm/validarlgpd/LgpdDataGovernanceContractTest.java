package org.espm.validarlgpd;

import org.espm.validarlgpd.service.LgpdInventoryService;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class LgpdDataGovernanceContractTest {

    @Test
    void exportedPersonalDataMustHaveDocumentedRiskAndAllFieldsNeedRetention() {
        var inventory = new LgpdInventoryService(new ObjectMapper()).all();

        inventory.forEach(item -> {
            assertNotNull(item.retentionPolicy(), item.fieldName() + " sem retenção");
            assertFalse(item.retentionPolicy().isBlank(), item.fieldName() + " sem retenção");

            if (item.exported()) {
                assertNotNull(item.risk(), item.fieldName() + " exportado sem risco documentado");
                assertFalse(item.risk().isBlank(), item.fieldName() + " exportado sem risco documentado");
            }

            if (item.presentInLogs()) {
                assertTrue(item.necessary(),
                        item.fieldName() + " presente em logs sem necessidade documentada");
            }
        });
    }
}
