package org.espm.consolidarcusto_finopsia;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "security.jwt.hmac-secret=test-secret-that-is-longer-than-thirty-two-characters",
        "FINOPS_SOURCE_SERVICE_TOKEN=test-service-token",
        "finops.fx.source=TEST",
        "finops.reconciliation.base-url=http://localhost:8082"
})
class ConsolidarCustoFinOpsIaApplicationTests {

    @Test
    void contextLoads() {
    }
}
