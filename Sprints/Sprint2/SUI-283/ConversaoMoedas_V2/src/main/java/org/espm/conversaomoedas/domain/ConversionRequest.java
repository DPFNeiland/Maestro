package org.espm.conversaomoedas.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ConversionRequest(
        @NotNull(message = "O valor original é obrigatório")
        @Positive(message = "O valor original deve ser maior que zero")
        BigDecimal originalAmount,

        @NotBlank
        @Size(min = 3, max = 3, message = "A moeda original deve ter 3 caracteres")
        String originalCurrency,

        @NotBlank
        @Size(min = 3, max = 3, message = "A moeda-alvo deve ter 3 caracteres")
        String targetCurrency
) {}