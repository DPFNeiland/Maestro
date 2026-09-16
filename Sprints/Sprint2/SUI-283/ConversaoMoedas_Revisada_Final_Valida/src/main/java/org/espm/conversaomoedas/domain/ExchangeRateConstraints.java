package org.espm.conversaomoedas.domain;

import java.math.BigDecimal;

public final class ExchangeRateConstraints {

    public static final int MAX_RATE_INTEGER_DIGITS = 18;
    public static final int NORMALIZED_SCALE = 4;

    private ExchangeRateConstraints() {
    }

    public static boolean exceedsRateIntegerDigitLimit(BigDecimal value) {
        int integerDigits = value.precision() - Math.max(value.scale(), 0);
        return integerDigits > MAX_RATE_INTEGER_DIGITS;
    }
}
