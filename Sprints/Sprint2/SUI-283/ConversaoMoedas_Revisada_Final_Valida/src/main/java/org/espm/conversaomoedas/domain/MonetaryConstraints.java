package org.espm.conversaomoedas.domain;

import java.math.BigDecimal;

public final class MonetaryConstraints {

    public static final int MAX_AMOUNT_INTEGER_DIGITS = 18;
    public static final int MAX_AMOUNT_SCALE = 2;

    private MonetaryConstraints() {
    }

    public static boolean exceedsAmountIntegerDigitLimit(BigDecimal value) {
        int integerDigits = value.precision() - Math.max(value.scale(), 0);
        return integerDigits > MAX_AMOUNT_INTEGER_DIGITS;
    }
}
