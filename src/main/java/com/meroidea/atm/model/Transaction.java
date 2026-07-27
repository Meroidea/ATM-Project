package com.meroidea.atm.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * An immutable record of a single account operation.
 *
 * <p>Transactions capture what happened, how much money moved and the balance
 * that resulted, together with the moment the operation occurred. They are the
 * building blocks of an account's mini statement.
 */
public final class Transaction {

    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final LocalDateTime timestamp;

    public Transaction(TransactionType type, BigDecimal amount, BigDecimal balanceAfter) {
        this.type = Objects.requireNonNull(type, "type");
        this.amount = Objects.requireNonNull(amount, "amount");
        this.balanceAfter = Objects.requireNonNull(balanceAfter, "balanceAfter");
        this.timestamp = LocalDateTime.now();
    }

    public TransactionType type() {
        return type;
    }

    public BigDecimal amount() {
        return amount;
    }

    public BigDecimal balanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime timestamp() {
        return timestamp;
    }
}
