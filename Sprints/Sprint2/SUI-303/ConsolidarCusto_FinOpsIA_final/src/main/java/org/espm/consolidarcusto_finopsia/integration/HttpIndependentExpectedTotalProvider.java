package org.espm.consolidarcusto_finopsia.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

@Component
public class HttpIndependentExpectedTotalProvider implements IndependentExpectedTotalProvider {
    private final RestClient client;
    private final String baseUrl;
    private final String serviceToken;

    public HttpIndependentExpectedTotalProvider(
            RestClient.Builder builder,
            @Value("${finops.reconciliation.base-url:http://localhost:8082}") String baseUrl,
            @Value("${FINOPS_SOURCE_SERVICE_TOKEN:}") String serviceToken) {
        if (serviceToken == null || serviceToken.isBlank()) {
            throw new IllegalStateException("FINOPS_SOURCE_SERVICE_TOKEN deve ser configurado");
        }
        this.client = builder.build();
        this.baseUrl = baseUrl;
        this.serviceToken = serviceToken;
    }

    @Override
    public BigDecimal getExpectedTotal(String tenantId, String period) {
        try {
            return client.get()
                    .uri(baseUrl + "/api/finops/reference-totals/{tenantId}/{period}", tenantId, period)
                    .header("Authorization", "Bearer " + serviceToken)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(BigDecimal.class);
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("Falha ao obter total independente da fonte de reconciliação", ex);
        }
    }
}
