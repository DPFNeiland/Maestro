package org.espm.consolidarcusto_finopsia.domain;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CostParcel(
        @NotBlank String parcelId,
        @NotBlank String tenantId,
        @NotBlank String department,
        @NotBlank String toolOrModel,
        @NotNull ComponentType componentType,
        @DecimalMin(value = "0.0", inclusive = true) BigDecimal originalAmount,
        @NotBlank String originalCurrency
) {}
