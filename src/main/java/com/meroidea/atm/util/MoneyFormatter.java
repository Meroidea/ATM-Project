package com.meroidea.atm.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Centralises how monetary values are rendered so every screen and log line
 * shows amounts the same way.
 */
public final class MoneyFormatter {

    private static final NumberFormat CURRENCY = NumberFormat.getCurrencyInstance(Locale.US);

    private MoneyFormatter() {
    }

    /**
     * @param amount a monetary value; {@code null} is treated as zero.
     * @return the value formatted as US currency, e.g. {@code $1,250.00}.
     */
    public static String format(BigDecimal amount) {
        return CURRENCY.format(amount == null ? BigDecimal.ZERO : amount);
    }
}
