package org.espm.indicecoberturakpi.domain;

import jakarta.validation.constraints.NotBlank;

public record KpiInput(
        @NotBlank String kpiName,
        @NotBlank String period) {
}
