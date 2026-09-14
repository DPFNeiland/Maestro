package org.espm.implementaralertas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record BillingRequest(
        @NotBlank
        String frequency,

        @NotNull
        LocalDate expectedInvoiceDate,

        LocalDate lastInvoiceDate,

        @Pattern(regexp = "^[A-Za-z0-9_.:-]{1,150}$", message = "sourceReference possui formato inválido")
        String sourceReference
) {
}
