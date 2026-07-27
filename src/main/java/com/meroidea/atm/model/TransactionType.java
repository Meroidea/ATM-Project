package com.meroidea.atm.model;

/**
 * Enumerates the kinds of operations that can be recorded against an account.
 *
 * <p>Each type carries a human friendly label that is reused by both the
 * command line and graphical front ends so wording stays consistent.
 */
public enum TransactionType {

    DEPOSIT("Deposit"),
    WITHDRAWAL("Withdrawal"),
    BALANCE_INQUIRY("Balance Inquiry");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    /**
     * @return a display friendly name for this transaction type.
     */
    public String label() {
        return label;
    }
}
