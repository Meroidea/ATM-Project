package com.meroidea.atm.cli;

import com.meroidea.atm.model.Account;
import com.meroidea.atm.model.InsufficientFundsException;
import com.meroidea.atm.model.Transaction;
import com.meroidea.atm.service.Bank;
import com.meroidea.atm.util.InputParser;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * A text based ATM terminal.
 *
 * <p>This is the modern successor to the project's original single file
 * program. The banking rules now live in the model and service layers, so this
 * class is concerned only with reading input and drawing screens.
 */
public class ConsoleATM {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private static final int MAX_ATTEMPTS = 3;

    private final Bank bank;
    private final Scanner scanner;

    public ConsoleATM(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    /**
     * Runs the full session: banner, authentication, then the account menu.
     */
    public void run() {
        printBanner();
        Optional<Account> account = authenticate();
        if (account.isEmpty()) {
            System.out.println("\nMaximum attempts reached. Your session has been locked. Please try again later.");
            return;
        }
        serve(account.get());
    }

    private Optional<Account> authenticate() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.print("Enter your account number: ");
            String number = scanner.next();
            System.out.print("Enter your PIN: ");
            String pin = scanner.next();

            Optional<Account> account = bank.authenticate(number, pin);
            if (account.isPresent()) {
                System.out.println("\nWelcome back, " + account.get().holderName() + "!");
                return account;
            }
            int remaining = MAX_ATTEMPTS - attempt;
            System.out.println("\nIncorrect account number or PIN."
                    + (remaining > 0 ? " Attempts remaining: " + remaining + "\n" : ""));
        }
        return Optional.empty();
    }

    private void serve(Account account) {
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice: ");
            String choice = scanner.next();

            switch (choice) {
                case "1" -> showBalance(account);
                case "2" -> deposit(account);
                case "3" -> withdraw(account);
                case "4" -> showHistory(account);
                case "5" -> {
                    running = false;
                    System.out.println("\nThank you for banking with us, " + account.holderName() + ". See you next time!");
                }
                default -> System.out.println("Invalid selection. Please choose a number from the menu.");
            }
        }
    }

    private void showBalance(Account account) {
        account.recordInquiry();
        System.out.println("\nYour current balance is " + account.formattedBalance());
    }

    private void deposit(Account account) {
        BigDecimal amount = readAmount("Enter amount to deposit: $");
        if (amount == null) {
            return;
        }
        Transaction transaction = account.deposit(amount);
        System.out.println("Deposit successful. Updated balance: "
                + account.formattedBalance() + " (" + transaction.type().label() + ")");
    }

    private void withdraw(Account account) {
        BigDecimal amount = readAmount("Enter amount to withdraw: $");
        if (amount == null) {
            return;
        }
        try {
            account.withdraw(amount);
            System.out.println("Withdrawal successful. Updated balance: " + account.formattedBalance());
        } catch (InsufficientFundsException e) {
            System.out.println("Sorry! " + e.getMessage());
        }
    }

    private void showHistory(Account account) {
        List<Transaction> history = account.history();
        if (history.isEmpty()) {
            System.out.println("\nNo transactions yet.");
            return;
        }
        System.out.println("\nRecent transactions (most recent first):");
        for (Transaction transaction : history) {
            System.out.printf("  %s  %-16s  balance %s%n",
                    transaction.timestamp().format(STAMP),
                    transaction.type().label(),
                    com.meroidea.atm.util.MoneyFormatter.format(transaction.balanceAfter()));
        }
    }

    private BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        String raw = scanner.next();
        try {
            BigDecimal amount = InputParser.parseAmount(raw);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Amount must be greater than zero.");
                return null;
            }
            return amount;
        } catch (NumberFormatException e) {
            System.out.println("That is not a valid amount.");
            return null;
        }
    }

    private void printBanner() {
        System.out.println("============================================");
        System.out.println("            MeroBank ATM Terminal           ");
        System.out.println("============================================");
        System.out.println("Demo login -> account: 123456   PIN: 0000\n");
    }

    private void printMenu() {
        System.out.println("""

                Please select an option:
                  1. Check balance
                  2. Deposit
                  3. Withdraw
                  4. Transaction history
                  5. Exit""");
    }
}
