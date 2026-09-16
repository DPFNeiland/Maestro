package org.espm.conversaomoedas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

class FrankfurterExchangeRateProviderTest {

    private MockRestServiceServer server;
    private FrankfurterExchangeRateProvider provider;

    @BeforeEach
    void setUp() {
        RestClient restClient = RestClient.builder().baseUrl("http://localhost").build();
        server = MockRestServiceServer.bindTo(restClient).build();
        provider = new FrankfurterExchangeRateProvider(restClient);
    }

    @Test
    void shouldReturnRateForSuccessfulResponse() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/USD"))
                .andRespond(withSuccess("""
                        {
                          "date": "2026-09-16",
                          "base": "BRL",
                          "quote": "USD",
                          "rate": 0.19588
                        }
                        """, APPLICATION_JSON));

        Optional<ExchangeRateQuote> quote = provider.getRate("brl", "usd");

        assertEquals(new BigDecimal("0.19588"), quote.orElseThrow().rate());
        assertEquals(LocalDate.of(2026, 9, 16), quote.orElseThrow().rateDate());
        server.verify();
    }

    @Test
    void shouldReturnEmptyWhenPairIsNotAvailable() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/JPY"))
                .andRespond(withResourceNotFound());

        assertEquals(Optional.empty(), provider.getRate("BRL", "JPY"));
        server.verify();
    }

    @Test
    void shouldRejectUnsupportedCurrencyWhenProviderReturns400() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/ZZZ"))
                .andRespond(withStatus(BAD_REQUEST));

        ExchangeRateProviderRequestException exception = assertThrows(
                ExchangeRateProviderRequestException.class,
                () -> provider.getRate("BRL", "ZZZ"));

        assertEquals("Código de moeda não suportado pelo provider Frankfurter", exception.getMessage());
        server.verify();
    }

    @Test
    void shouldRejectUnsupportedCurrencyWhenProviderReturns422() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/ZZZ"))
                .andRespond(withStatus(UNPROCESSABLE_ENTITY));

        ExchangeRateProviderRequestException exception = assertThrows(
                ExchangeRateProviderRequestException.class,
                () -> provider.getRate("BRL", "ZZZ"));

        assertEquals("Código de moeda não suportado pelo provider Frankfurter", exception.getMessage());
        server.verify();
    }

    @Test
    void shouldTranslateServerFailureToProviderException() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/USD"))
                .andRespond(withServerError());

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> provider.getRate("BRL", "USD"));

        assertEquals("Frankfurter respondeu com HTTP 500", exception.getMessage());
        server.verify();
    }

    @Test
    void shouldRejectResponseForDifferentCurrencyPair() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/USD"))
                .andRespond(withSuccess("""
                        {
                          "date": "2026-09-16",
                          "base": "EUR",
                          "quote": "USD",
                          "rate": 1.08
                        }
                        """, APPLICATION_JSON));

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> provider.getRate("BRL", "USD"));

        assertEquals("Frankfurter retornou um par de moedas diferente do solicitado", exception.getMessage());
        server.verify();
    }

    @Test
    void shouldRejectInvalidRateDateFromProvider() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/USD"))
                .andRespond(withSuccess("""
                        {
                          "date": "not-a-date",
                          "base": "BRL",
                          "quote": "USD",
                          "rate": 0.19588
                        }
                        """, APPLICATION_JSON));

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> provider.getRate("BRL", "USD"));

        assertEquals("Frankfurter retornou uma data de cotação inválida", exception.getMessage());
        server.verify();
    }

    @Test
    void shouldRejectZeroRateFromProvider() {
        server.expect(requestTo("http://localhost/v2/rate/BRL/USD"))
                .andRespond(withSuccess("""
                        {
                          "date": "2026-09-16",
                          "base": "BRL",
                          "quote": "USD",
                          "rate": 0
                        }
                        """, APPLICATION_JSON));

        ExchangeRateProviderException exception = assertThrows(
                ExchangeRateProviderException.class,
                () -> provider.getRate("BRL", "USD"));

        assertEquals("Frankfurter retornou uma taxa inválida", exception.getMessage());
        server.verify();
    }

    @Test
    void shouldExposeFrankfurterAsSource() {
        assertEquals("FRANKFURTER", provider.source());
    }
}
