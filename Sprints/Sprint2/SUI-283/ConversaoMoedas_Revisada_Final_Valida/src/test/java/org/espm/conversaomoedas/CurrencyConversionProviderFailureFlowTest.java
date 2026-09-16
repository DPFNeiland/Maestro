package org.espm.conversaomoedas;

import org.espm.conversaomoedas.service.ExchangeRateProvider;
import org.espm.conversaomoedas.service.ExchangeRateQuote;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(CurrencyConversionProviderFailureFlowTest.InvalidProviderConfiguration.class)
class CurrencyConversionProviderFailureFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class InvalidProviderConfiguration {
        @Bean
        @Primary
        ExchangeRateProvider invalidProvider() {
            return new ExchangeRateProvider() {
                @Override
                public Optional<ExchangeRateQuote> getRate(String originalCurrency, String targetCurrency) {
                    throw new IllegalStateException("secret-provider-detail");
                }

                @Override
                public String source() {
                    return "INVALID";
                }
            };
        }
    }

    @Test
    void shouldExpose503WhenProviderFailsUnexpectedly() throws Exception {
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
                .andExpect(jsonPath("$.title").value("Serviço de câmbio indisponível"))
                .andExpect(jsonPath("$.detail").value("Não foi possível consultar a taxa de câmbio."));
    }
}
