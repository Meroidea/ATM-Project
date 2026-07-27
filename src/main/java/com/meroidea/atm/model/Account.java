package com.meroidea.atm.model;

import com.meroidea.atm.util.MoneyFormatter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A bank account owned by a single customer.
 *
 * <p>The account guards its own invariants: balances never go negative and
 * every mutation is journalled as a {@link Transaction}. The PIN is stored as
 * a salted hash rather than in clear text so that a leaked object never
 * reveals the customer's secret.
 */
public class Account {

    private final String accountNumber;
    private final String holderName;
    private final String pinHash;
    private BigDecimal balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(String accountNumber, String holderName, String pin, BigDecimal openingBalance) {
        this.accountNumber = Objects.requireNonNull(accountNumber, "accountNumber");
        this.holderName = Objects.requireNonNull(holderName, "holderName");
        this.pinHash = PinSecurity.hash(pin);
        this.balance = Objects.requireNonNull(openingBalance, "openingBalance");
    }

    public String accountNumber() {
        return accountNumber;
    }

    public String holderName() {
        return holderName;
    }

    public BigDecimal balance() {
        return balance;
    }

    /**
     * @return the current balance rendered as a currency string, e.g. {@code $1,250.00}.
     */
    public String formattedBalance() {
        return MoneyFormatter.format(balance);
    }

    /**
     * @return {@code true} when the supplied PIN matches the one on file.
     */
    public boolean verifyPin(String candidate) {
        return PinSecurity.matches(candidate, pinHash);
    }

    /**
     * Adds funds to the account.
     *
     * @param amount a strictly positive amount to credit.
     * @return the transaction that was journalled.
     * @throws IllegalArgumentException if the amount is not positive.
     */
    public Transaction deposit(BigDecimal amount) {
        requirePositive(amount);
        balance = balance.add(amount);
        return record(TransactionType.DEPOSIT, amount);
    }

    /**
     * Removes funds from the account.
     *
     * @param amount a strictly positive amount to debit.
     * @return the transaction that was journalled.
     * @throws IllegalArgumentException if the amount is not positive.
     * @throws InsufficientFundsException if the amount exceeds the balance.
     */
    public Transaction withdraw(BigDecimal amount) {
        requirePositive(amount);
        if (amount.compareTo(balance) > 0) {
            throw new InsufficientFundsException(amount, balance);
        }
        balance = balance.subtract(amount);
        return record(TransactionType.WITHDRAWAL, amount);
    }

    /**
     * Journals a balance inquiry without changing the balance.
     *
     * @return the transaction that was journalled.
     */
    public Transaction recordInquiry() {
        return record(TransactionType.BALANCE_INQUIRY, BigDecimal.ZERO);
    }

    /**
     * @return an unmodifiable, most-recent-first view of this account's history.
     */
    public List<Transaction> history() {
        List<Transaction> reversed = new ArrayList<>(history);
        Collections.reverse(reversed);
        return Collections.unmodifiableList(reversed);
    }

    private Transaction record(TransactionType type, BigDecimal amount) {
        Transaction transaction = new Transaction(type, amount, balance);
        history.add(transaction);
        return transaction;
    }

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}
