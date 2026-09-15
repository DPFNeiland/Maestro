package org.espm.validarlgpd.domain;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO retained only for backward compatibility with clients that need to name a field.
 * Compliance validation itself does not accept this structure and always evaluates the full inventory.
 */
public record PersonalDataRecord(
        @NotBlank String tableName,
        @NotBlank String fieldName
) {}
