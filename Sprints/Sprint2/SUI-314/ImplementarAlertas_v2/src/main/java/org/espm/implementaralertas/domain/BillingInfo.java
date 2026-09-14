package org.espm.implementaralertas.domain;

import java.time.LocalDate;

public record BillingInfo(
        String frequency,
        LocalDate expectedInvoiceDate,
        LocalDate lastInvoiceDate,
        String sourceReference
) {
}
