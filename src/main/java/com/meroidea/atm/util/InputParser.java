package com.meroidea.atm.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Small parsing helpers shared by the console and graphical front ends.
 */
public final class InputParser {

    private InputParser() {
    }

    /**
     * Parses a user supplied money string into a normalised {@link BigDecimal}.
     *
     * <p>Leading currency symbols, thousands separators and surrounding
     * whitespace are tolerated. The result is rounded to two decimal places.
     *
     * @param raw the text entered by the user.
     * @return the parsed amount.
     * @throws NumberFormatException if the text is not a valid amount.
     */
    public static BigDecimal parseAmount(String raw) {
        if (raw == null) {
            throw new NumberFormatException("No amount provided.");
        }
        String cleaned = raw.trim().replace("$", "").replace(",", "");
        if (cleaned.isEmpty()) {
            throw new NumberFormatException("No amount provided.");
        }
        return new BigDecimal(cleaned).setScale(2, RoundingMode.HALF_UP);
    }
}
