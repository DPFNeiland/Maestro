package org.espm.conversaomoedas.service;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "exchange-rate.provider")
public record ExchangeRateProviderProperties(
        @NotBlank(message = "A URL base do provider de câmbio é obrigatória")
        String baseUrl,

        @Min(value = 1, message = "O timeout de conexão deve ser maior que zero")
        long connectTimeoutMs,

        @Min(value = 1, message = "O timeout de leitura deve ser maior que zero")
        long readTimeoutMs
) {
}
