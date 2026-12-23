package com.splitmate.validation;

import java.math.BigDecimal;

public final class Money {
    private Money() {}

    public static BigDecimal positive(BigDecimal value) {
        if (value == null || value.signum() <= 0 || value.scale() > 2
                || value.precision() - value.scale() > 16) {
            throw new IllegalArgumentException("Expected positive money with up to two decimal places");
        }
        return value.setScale(2);
    }
}
