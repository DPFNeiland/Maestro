package org.espm.implementaralertas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AlertEvaluationRequest(
        @NotBlank
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "O período deve seguir o formato YYYY-MM")
        String period,

        @NotNull
        @DecimalMin(value = "0.00", inclusive = true, message = "O consumo não pode ser negativo")
        BigDecimal currentSpend,

        @NotNull
        @Positive(message = "O limite do orçamento deve ser maior que zero")
        BigDecimal budgetLimit,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{3}", message = "A moeda deve ter 3 caracteres")
        String currency,

        LocalDate licenseExpirationDate,

        @Valid
        BillingRequest billing
) {
}
