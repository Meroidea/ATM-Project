package com.meroidea.atm.service;

import com.meroidea.atm.model.Account;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * An in-memory directory of accounts and the single entry point for
 * authentication.
 *
 * <p>The bank is deliberately storage agnostic: front ends talk to this class
 * rather than to {@link Account} instances directly, which keeps the door open
 * for a future database or REST backed implementation without touching the UI.
 */
public class Bank {

    private final Map<String, Account> accounts = new HashMap<>();

    /**
     * Registers an account with the bank.
     *
     * @return the same account, to allow fluent seeding.
     */
    public Account register(Account account) {
        accounts.put(account.accountNumber(), account);
        return account;
    }

    /**
     * Attempts to authenticate a customer.
     *
     * @param accountNumber the account number entered at the terminal.
     * @param pin           the PIN entered at the terminal.
     * @return the matching account when the credentials are valid, otherwise empty.
     */
    public Optional<Account> authenticate(String accountNumber, String pin) {
        Account account = accounts.get(accountNumber);
        if (account != null && account.verifyPin(pin)) {
            return Optional.of(account);
        }
        return Optional.empty();
    }

    /**
     * Builds a bank pre-populated with a demo account so the application can be
     * explored immediately without any setup.
     *
     * <p>Demo credentials: account {@code 123456}, PIN {@code 0000}.
     *
     * @return a ready to use bank instance.
     */
    public static Bank withDemoData() {
        Bank bank = new Bank();
        bank.register(new Account("123456", "Meroidea", "0000", new BigDecimal("500.00")));
        return bank;
    }
}
