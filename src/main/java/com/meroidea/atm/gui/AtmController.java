package com.meroidea.atm.gui;

import com.meroidea.atm.model.Account;
import com.meroidea.atm.model.InsufficientFundsException;
import com.meroidea.atm.service.Bank;
import com.meroidea.atm.util.MoneyFormatter;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * The brain of the graphical ATM.
 *
 * <p>It is a compact state machine: the numeric keypad feeds digits and the
 * CANCEL / CLEAR / ENTER keys, while the eight soft-keys beside the screen pick
 * context-sensitive options. The view ({@link AtmScreen} / {@link AtmMachinePanel})
 * only reads state from here and asks to repaint via {@link #onChange}.
 */
class AtmController {

    /** Number of soft-keys down each side of the screen. */
    static final int SIDE_KEYS = 4;

    private static final int MAX_ATTEMPTS = 3;
    private static final int MAX_ACCOUNT_DIGITS = 10;
    private static final int MAX_PIN_DIGITS = 6;
    private static final int MAX_AMOUNT_DIGITS = 9; // in cents

    private final Bank bank;
    private Runnable onChange = () -> { };

    private ScreenState state = ScreenState.WELCOME;
    private Account account;
    private String accountNumber = "";
    private final StringBuilder input = new StringBuilder();
    private String message = "";
    private String receiptTitle = "";
    private String receiptDetail = "";
    private int failedAttempts;

    AtmController(Bank bank) {
        this.bank = bank;
    }

    void setOnChange(Runnable onChange) {
        this.onChange = onChange;
    }

    // ----- state accessors used by the view -----

    ScreenState state() {
        return state;
    }

    Account account() {
        return account;
    }

    String input() {
        return input.toString();
    }

    String message() {
        return message;
    }

    String receiptTitle() {
        return receiptTitle;
    }

    String receiptDetail() {
        return receiptDetail;
    }

    /** The amount currently being typed, interpreted as cents. */
    BigDecimal typedAmount() {
        if (input.length() == 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(input.toString()).movePointLeft(2);
    }

    String typedAmountText() {
        return MoneyFormatter.format(typedAmount());
    }

    // ----- soft-key labels, top to bottom -----

    String[] leftLabels() {
        String[] labels = new String[SIDE_KEYS];
        if (state == ScreenState.MENU) {
            labels[0] = "Balance";
            labels[1] = "Deposit";
            labels[2] = "Statement";
        }
        return labels;
    }

    String[] rightLabels() {
        String[] labels = new String[SIDE_KEYS];
        switch (state) {
            case MENU -> {
                labels[0] = "Withdraw";
                labels[3] = "Exit";
            }
            case BALANCE, HISTORY, RECEIPT -> labels[3] = "Back";
            case DEPOSIT_AMOUNT, WITHDRAW_AMOUNT -> labels[3] = "Cancel";
            default -> { }
        }
        return labels;
    }

    // ----- soft-key presses -----

    void pressLeft(int index) {
        if (state == ScreenState.MENU) {
            switch (index) {
                case 0 -> showBalance();
                case 1 -> startAmountEntry(ScreenState.DEPOSIT_AMOUNT, "Deposit — enter amount");
                case 2 -> showHistory();
                default -> { }
            }
        }
    }

    void pressRight(int index) {
        switch (state) {
            case MENU -> {
                if (index == 0) {
                    startAmountEntry(ScreenState.WITHDRAW_AMOUNT, "Withdraw — enter amount");
                } else if (index == 3) {
                    goodbye();
                }
            }
            case BALANCE, HISTORY, RECEIPT -> {
                if (index == 3) {
                    toMenu(null);
                }
            }
            case DEPOSIT_AMOUNT, WITHDRAW_AMOUNT -> {
                if (index == 3) {
                    toMenu("Cancelled.");
                }
            }
            default -> { }
        }
    }

    // ----- keypad presses -----

    void pressDigit(char digit) {
        switch (state) {
            case WELCOME -> begin();
            case ACCOUNT_ENTRY -> appendBounded(digit, MAX_ACCOUNT_DIGITS);
            case PIN_ENTRY -> appendBounded(digit, MAX_PIN_DIGITS);
            case DEPOSIT_AMOUNT, WITHDRAW_AMOUNT -> {
                if (!(input.length() == 0 && digit == '0')) {
                    appendBounded(digit, MAX_AMOUNT_DIGITS);
                }
            }
            case LOCKED, GOODBYE, RECEIPT, BALANCE, HISTORY -> { /* ignore digits */ }
            default -> { }
        }
        changed();
    }

    void pressClear() {
        if (input.length() > 0) {
            input.setLength(0);
        }
        changed();
    }

    void pressCancel() {
        switch (state) {
            case ACCOUNT_ENTRY, PIN_ENTRY, LOCKED, GOODBYE, RECEIPT, BALANCE, HISTORY -> reset();
            case DEPOSIT_AMOUNT, WITHDRAW_AMOUNT -> toMenu("Cancelled.");
            default -> reset();
        }
        changed();
    }

    void pressEnter() {
        switch (state) {
            case WELCOME -> begin();
            case ACCOUNT_ENTRY -> submitAccount();
            case PIN_ENTRY -> submitPin();
            case DEPOSIT_AMOUNT -> confirmDeposit();
            case WITHDRAW_AMOUNT -> confirmWithdraw();
            case LOCKED, GOODBYE -> reset();
            case BALANCE, HISTORY, RECEIPT -> toMenu(null);
            default -> { }
        }
        changed();
    }

    // ----- transitions -----

    private void begin() {
        state = ScreenState.ACCOUNT_ENTRY;
        message = "Enter your account number, then press ENTER.";
        input.setLength(0);
    }

    private void appendBounded(char digit, int max) {
        if (input.length() < max) {
            input.append(digit);
        }
    }

    private void submitAccount() {
        if (input.length() == 0) {
            message = "Please enter your account number.";
            return;
        }
        accountNumber = input.toString();
        input.setLength(0);
        state = ScreenState.PIN_ENTRY;
        message = "Enter your PIN, then press ENTER.";
    }

    private void submitPin() {
        Optional<Account> match = bank.authenticate(accountNumber, input.toString());
        input.setLength(0);
        if (match.isPresent()) {
            account = match.get();
            failedAttempts = 0;
            toMenu(null);
            return;
        }
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            state = ScreenState.LOCKED;
            message = "Card retained after 3 incorrect attempts. Please contact your branch.";
        } else {
            state = ScreenState.ACCOUNT_ENTRY;
            message = "Incorrect details. Attempts remaining: " + (MAX_ATTEMPTS - failedAttempts);
        }
    }

    private void toMenu(String note) {
        state = ScreenState.MENU;
        input.setLength(0);
        message = note != null ? note : "Please choose an option using the keys beside the screen.";
    }

    private void showBalance() {
        account.recordInquiry();
        state = ScreenState.BALANCE;
        message = "Available balance";
    }

    private void showHistory() {
        state = ScreenState.HISTORY;
        message = "Mini statement — most recent first";
    }

    private void startAmountEntry(ScreenState target, String prompt) {
        state = target;
        input.setLength(0);
        message = prompt;
    }

    private void confirmDeposit() {
        BigDecimal amount = typedAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            message = "Please enter an amount greater than zero.";
            return;
        }
        account.deposit(amount);
        showReceipt("Deposit accepted", MoneyFormatter.format(amount) + " added to your account.");
    }

    private void confirmWithdraw() {
        BigDecimal amount = typedAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            message = "Please enter an amount greater than zero.";
            return;
        }
        try {
            account.withdraw(amount);
            showReceipt("Please take your cash", MoneyFormatter.format(amount) + " dispensed.");
        } catch (InsufficientFundsException e) {
            message = "Insufficient funds. Your balance is " + account.formattedBalance() + ".";
        }
    }

    private void showReceipt(String title, String detail) {
        state = ScreenState.RECEIPT;
        input.setLength(0);
        receiptTitle = title;
        receiptDetail = detail;
        message = "New balance: " + account.formattedBalance();
    }

    private void goodbye() {
        state = ScreenState.GOODBYE;
        message = "Thank you for banking with MeroBank" + (account != null ? ", " + account.holderName() : "") + ".";
        account = null;
        accountNumber = "";
        input.setLength(0);
    }

    /** Returns the machine to its idle welcome screen, ready for the next customer. */
    void reset() {
        state = ScreenState.WELCOME;
        account = null;
        accountNumber = "";
        input.setLength(0);
        failedAttempts = 0;
        message = "";
        receiptTitle = "";
        receiptDetail = "";
    }

    private void changed() {
        onChange.run();
    }
}
