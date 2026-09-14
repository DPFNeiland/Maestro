package org.espm.validarlgpd;

import org.espm.validarlgpd.domain.LgpdChecklistResult;
import org.espm.validarlgpd.domain.PersonalDataRecord;
import org.espm.validarlgpd.service.LgpdComplianceService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LgpdComplianceServiceTest {

    private final LgpdComplianceService service = new LgpdComplianceService();

    @Test
    void shouldFailWhenUndocumentedFieldHasNoAcceptedRisk() {
        List<PersonalDataRecord> records = List.of(
                new PersonalDataRecord("email", "Contact", "Authentication", true, "30 days", false, false, false, null, false),
                new PersonalDataRecord("shadowField", "Unknown", "", false, "Permanent", true, true, true, null, false)
        );

        LgpdChecklistResult result = service.evaluate(records);
        assertFalse(result.compliant());
        assertFalse(result.violations().isEmpty());
    }

    @Test
    void shouldPassWhenAllFieldsAreJustifiedOrRisksAreFormalized() {
        List<PersonalDataRecord> records = List.of(
                new PersonalDataRecord("email", "Contact", "Authentication", true, "30 days", false, false, false, null, false),
                new PersonalDataRecord("legacyField", "Metadata", "Audit trail", false, "90 days", false, false, true, "Ícaro Dias", true)
        );

        LgpdChecklistResult result = service.evaluate(records);
        assertTrue(result.compliant());
        assertEquals(1, result.pendingRisks().size());
    }
}