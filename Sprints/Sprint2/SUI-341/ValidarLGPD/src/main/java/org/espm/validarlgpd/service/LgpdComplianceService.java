package org.espm.validarlgpd.service;

import org.espm.validarlgpd.domain.LgpdChecklistResult;
import org.espm.validarlgpd.domain.PersonalDataRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LgpdComplianceService {

    public LgpdChecklistResult evaluate(List<PersonalDataRecord> records) {
        List<String> violations = new ArrayList<>();
        List<String> pendingRisks = new ArrayList<>();

        for (PersonalDataRecord r : records) {
            // Regra: Campos sem finalidade documentada e sem risco aceito formalmente geram violação
            if (r.hasUndocumentedPurpose() && !r.riskAccepted()) {
                violations.add("Violação de Minimização: Campo sem finalidade documentada e risco não aceito formalmente -> " + r.fieldName());
            }

            // Regra: Riscos aceitos exigem obrigatoriamente um responsável formal definido
            if (r.hasUndocumentedPurpose() && r.riskAccepted() && (r.riskOwner() == null || r.riskOwner().isBlank())) {
                violations.add("Violação de Processo: Risco aceito sem responsável formal definido -> " + r.fieldName());
            }

            // Regra: Registra riscos formalmente aceitos com devido aceite documentado
            if (r.hasUndocumentedPurpose() && r.riskAccepted() && r.riskOwner() != null && !r.riskOwner().isBlank()) {
                pendingRisks.add("Risco formalmente aceito sob responsabilidade de [" + r.riskOwner() + "] -> " + r.fieldName());
            }

            // Regra: Dados expostos em logs sem justificativa estrita violam minimização
            if (r.exposedInLogs() && !r.necessityJustified()) {
                violations.add("Violação de Logs: Dado exposto em logs sem justificativa de necessidade -> " + r.fieldName());
            }
        }

        boolean compliant = violations.isEmpty();
        return new LgpdChecklistResult(compliant, violations, pendingRisks, records.size());
    }
}