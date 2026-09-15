package org.espm.consolidarcusto_finopsia.integration;

import java.math.BigDecimal;

public interface IndependentExpectedTotalProvider {
    BigDecimal getExpectedTotal(String tenantId, String period);
}
