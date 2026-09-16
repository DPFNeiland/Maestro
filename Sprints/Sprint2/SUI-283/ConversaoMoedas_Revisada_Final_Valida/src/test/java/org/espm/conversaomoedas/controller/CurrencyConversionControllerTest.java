package org.espm.conversaomoedas.controller;

import org.espm.conversaomoedas.domain.ConversionStatus;
import org.espm.conversaomoedas.domain.TraceableCurrencyConversion;
import org.espm.conversaomoedas.service.CurrencyConversionService;
import org.espm.conversaomoedas.service.ExchangeRateProviderException;
import org.espm.conversaomoedas.service.UnsupportedConversionResultException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyConversionController.class)
class CurrencyConversionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CurrencyConversionService service;

    @Test
    void shouldReturnOkForSuccessfulConversion() throws Exception {
        when(service.convert(any())).thenReturn(successfulConversion());

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.quoteId").value("quote-1"))
                .andExpect(jsonPath("$.source").value("MOCK"))
                .andExpect(jsonPath("$.convertedAt").value("2026-09-16T09:00:00Z"))
                .andExpect(jsonPath("$.rateDate").value("2026-09-16"))
                .andExpect(jsonPath("$.exchangeRate").value(0.1850))
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.originalCurrency").value("BRL"))
                .andExpect(jsonPath("$.targetAmount").value(18.50))
                .andExpect(jsonPath("$.targetCurrency").value("USD"));
    }

    @Test
    void shouldReturnAcceptedWhenRateIsPending() throws Exception {
        when(service.convert(any())).thenReturn(pendingConversion());

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "JPY"
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("PENDING_RATE"))
                .andExpect(jsonPath("$.quoteId").value("quote-2"))
                .andExpect(jsonPath("$.source").value("MOCK"))
                .andExpect(jsonPath("$.convertedAt").value("2026-09-16T09:00:00Z"))
                .andExpect(jsonPath("$.rateDate").doesNotExist())
                .andExpect(jsonPath("$.exchangeRate").doesNotExist())
                .andExpect(jsonPath("$.targetAmount").doesNotExist())
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.originalCurrency").value("BRL"))
                .andExpect(jsonPath("$.targetCurrency").value("JPY"));
    }

    @Test
    void shouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 0,
                                  "originalCurrency": "BR",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void shouldReturnBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("JSON inválido"));
    }

    @Test
    void shouldReturnServiceUnavailableWhenProviderFails() throws Exception {
        when(service.convert(any())).thenThrow(new ExchangeRateProviderException(
                "Não foi possível consultar a taxa de câmbio"));

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Serviço de câmbio indisponível"));
    }


    @Test
    void shouldReturnInternalServerErrorWithoutExposingUnexpectedExceptionDetails() throws Exception {
        when(service.convert(any())).thenThrow(new IllegalStateException("secret-internal-detail"));

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado ao processar a requisição."));
    }


    @Test
    void shouldReturnNotAcceptableForUnsupportedResponseType() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .accept(MediaType.APPLICATION_XML)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isNotAcceptable())
                .andExpect(jsonPath("$.title").value("Formato de resposta não suportado"));
    }

    @Test
    void shouldReturnUnsupportedMediaTypeForUnsupportedRequestType() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.title").value("Tipo de conteúdo não suportado"));
    }

    @Test
    void shouldReturnNotFoundForUnknownEndpoint() throws Exception {
        mockMvc.perform(post("/api/currency/unknown")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"));
    }

    @Test
    void shouldReturnMethodNotAllowedForUnsupportedHttpMethod() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/currency/convert"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").value("Método HTTP não suportado"));
    }

    @Test
    void shouldReturnUnprocessableEntityWhenConversionResultIsUnsupported() throws Exception {
        when(service.convert(any())).thenThrow(
                new UnsupportedConversionResultException(
                        "O valor convertido excede o limite de 18 dígitos inteiros suportado"));

        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Resultado não suportado"));
    }

    private TraceableCurrencyConversion successfulConversion() {
        return new TraceableCurrencyConversion(
                "quote-1", "MOCK", Instant.parse("2026-09-16T09:00:00Z"),
                java.time.LocalDate.of(2026, 9, 16),
                new BigDecimal("0.1850"), new BigDecimal("100.00"), "BRL",
                new BigDecimal("18.50"), "USD", ConversionStatus.SUCCESS);
    }

    private TraceableCurrencyConversion pendingConversion() {
        return new TraceableCurrencyConversion(
                "quote-2", "MOCK", Instant.parse("2026-09-16T09:00:00Z"),
                null,
                null, new BigDecimal("100.00"), "BRL", null, "JPY",
                ConversionStatus.PENDING_RATE);
    }
}
