package com.meroidea.atm.model;

import com.meroidea.atm.util.MoneyFormatter;

import java.math.BigDecimal;

/**
 * Thrown when a withdrawal is requested for more money than an account holds.
 */
public class InsufficientFundsException extends RuntimeException {

    private final BigDecimal requested;
    private final BigDecimal available;

    public InsufficientFundsException(BigDecimal requested, BigDecimal available) {
        super("Insufficient funds: requested " + MoneyFormatter.format(requested)
                + " but only " + MoneyFormatter.format(available) + " is available.");
        this.requested = requested;
        this.available = available;
    }

    public BigDecimal requested() {
        return requested;
    }

    public BigDecimal available() {
        return available;
    }
}
