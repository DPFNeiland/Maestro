package org.espm.conversaomoedas.service;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

import org.espm.conversaomoedas.domain.ExchangeRateConstraints;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("prod")
public class FrankfurterExchangeRateProvider implements ExchangeRateProvider {

    private static final String SOURCE = "FRANKFURTER";

    private final RestClient restClient;

    public FrankfurterExchangeRateProvider(
            RestClient.Builder builder,
            ExchangeRateProviderProperties properties) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(properties.connectTimeoutMs()))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofMillis(properties.readTimeoutMs()));

        this.restClient = builder
                .baseUrl(normalizeBaseUrl(properties.baseUrl()))
                .requestFactory(requestFactory)
                .build();
    }

    FrankfurterExchangeRateProvider(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * Returns a quote when Frankfurter has data for the requested pair.
     * A 404 from Frankfurter means that no quote is available for that pair and is
     * therefore represented by Optional.empty(), which the service exposes as PENDING_RATE.
     */
    @Override
    public Optional<ExchangeRateQuote> getRate(String originalCurrency, String targetCurrency) {
        String original = normalizeCurrency(originalCurrency);
        String target = normalizeCurrency(targetCurrency);

        try {
            return restClient.get()
                    .uri("/v2/rate/{base}/{quote}", original, target)
                    .exchange((request, response) -> {
                        int status = response.getStatusCode().value();

                        if (status == 404) {
                            return Optional.empty();
                        }

                        if (status == 400 || status == 422) {
                            throw new ExchangeRateProviderRequestException(
                                    "Código de moeda não suportado pelo provider Frankfurter");
                        }

                        if (!response.getStatusCode().is2xxSuccessful()) {
                            throw new ExchangeRateProviderException(
                                    "Frankfurter respondeu com HTTP " + status);
                        }

                        FrankfurterRateResponse body = response.bodyTo(FrankfurterRateResponse.class);
                        validateResponse(body, original, target);
                        return Optional.of(new ExchangeRateQuote(body.rate(), LocalDate.parse(body.date())));
                    });
        } catch (ExchangeRateProviderException | ExchangeRateProviderRequestException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new ExchangeRateProviderException(
                    "Não foi possível consultar a taxa de câmbio no provider Frankfurter", ex);
        }
    }

    @Override
    public String source() {
        return SOURCE;
    }

    private static void validateResponse(FrankfurterRateResponse response, String original, String target) {
        if (response == null || response.date() == null || response.base() == null || response.quote() == null || response.rate() == null) {
            throw new ExchangeRateProviderException("Frankfurter retornou uma resposta incompleta");
        }

        if (!original.equalsIgnoreCase(response.base()) || !target.equalsIgnoreCase(response.quote())) {
            throw new ExchangeRateProviderException("Frankfurter retornou um par de moedas diferente do solicitado");
        }

        if (response.rate().signum() <= 0) {
            throw new ExchangeRateProviderException("Frankfurter retornou uma taxa inválida");
        }

        if (ExchangeRateConstraints.exceedsRateIntegerDigitLimit(response.rate())) {
            throw new ExchangeRateProviderException("Frankfurter retornou uma taxa acima do limite suportado");
        }

        try {
            LocalDate.parse(response.date());
        } catch (RuntimeException ex) {
            throw new ExchangeRateProviderException("Frankfurter retornou uma data de cotação inválida", ex);
        }
    }

    private static String normalizeCurrency(String currency) {
        if (currency == null || !currency.matches("[A-Za-z]{3}")) {
            throw new ExchangeRateProviderException("Código de moeda inválido para consulta no provider Frankfurter");
        }
        return currency.toUpperCase(Locale.ROOT);
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("A URL base do provider Frankfurter é obrigatória");
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private record FrankfurterRateResponse(
            String date,
            String base,
            String quote,
            BigDecimal rate) {
    }
}
