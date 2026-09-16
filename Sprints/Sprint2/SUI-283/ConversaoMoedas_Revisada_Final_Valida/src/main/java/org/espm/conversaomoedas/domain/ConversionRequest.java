package org.espm.conversaomoedas.domain;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Locale;

public record ConversionRequest(
        @NotNull(message = "O valor original é obrigatório")
        @Positive(message = "O valor original deve ser maior que zero")
        @Digits(integer = 18, fraction = 2, message = "O valor original deve ter no máximo 18 dígitos inteiros e 2 casas decimais")
        BigDecimal originalAmount,

        @NotBlank(message = "A moeda original é obrigatória")
        @Size(min = 3, max = 3, message = "A moeda original deve ter 3 caracteres")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "A moeda original deve conter 3 letras")
        String originalCurrency,

        @NotBlank(message = "A moeda-alvo é obrigatória")
        @Size(min = 3, max = 3, message = "A moeda-alvo deve ter 3 caracteres")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "A moeda-alvo deve conter 3 letras")
        String targetCurrency
) {
    public ConversionRequest {
        if (originalCurrency != null) {
            originalCurrency = originalCurrency.trim().toUpperCase(Locale.ROOT);
        }
        if (targetCurrency != null) {
            targetCurrency = targetCurrency.trim().toUpperCase(Locale.ROOT);
        }
    }
}
