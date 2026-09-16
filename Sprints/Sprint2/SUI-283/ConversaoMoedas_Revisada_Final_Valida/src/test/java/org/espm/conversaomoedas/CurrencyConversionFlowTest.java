package org.espm.conversaomoedas;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class CurrencyConversionFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldConvertUsingApplicationBeansAndConfiguredMockProvider() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "brl",
                                  "targetCurrency": "usd"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.originalCurrency").value("BRL"))
                .andExpect(jsonPath("$.targetAmount").value(18.50))
                .andExpect(jsonPath("$.targetCurrency").value("USD"))
                .andExpect(jsonPath("$.exchangeRate").value(0.1850))
                .andExpect(jsonPath("$.rateDate").value("2026-01-01"))
                .andExpect(jsonPath("$.source").value("MOCK"))
                .andExpect(jsonPath("$.quoteId").isNotEmpty())
                .andExpect(jsonPath("$.convertedAt").isNotEmpty());
    }

    @Test
    void shouldReturnPendingWhenPairIsUnsupported() throws Exception {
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
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.originalCurrency").value("BRL"))
                .andExpect(jsonPath("$.targetCurrency").value("JPY"))
                .andExpect(jsonPath("$.source").value("MOCK"))
                .andExpect(jsonPath("$.quoteId").isNotEmpty())
                .andExpect(jsonPath("$.convertedAt").isNotEmpty())
                .andExpect(jsonPath("$.rateDate").value(nullValue()))
                .andExpect(jsonPath("$.exchangeRate").value(nullValue()))
                .andExpect(jsonPath("$.targetAmount").value(nullValue()));
    }

    @Test
    void shouldRejectUnknownJsonProperty() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD",
                                  "unexpected": true
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("JSON inválido"));
    }

    @Test
    void shouldRejectInvalidAmountScale() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 1.234,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingCurrency() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": null,
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMissingTargetCurrency() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectAmountAboveIntegerDigitLimit() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 1000000000000000000.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUnsupportedContentType() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("100 BRL USD"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void shouldRejectBlankTargetCurrency() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 100.00,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
    }

    @Test
    void shouldRejectAmountWithTooManyFractionDigits() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 1.001,
                                  "originalCurrency": "BRL",
                                  "targetCurrency": "USD"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
    }

    @Test
    void shouldReturnUnprocessableEntityWhenConvertedAmountExceedsSupportedLimit() throws Exception {
        mockMvc.perform(post("/api/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "originalAmount": 999999999999999999.99,
                                  "originalCurrency": "EUR",
                                  "targetCurrency": "BRL"
                                }
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Resultado não suportado"));
    }

}
