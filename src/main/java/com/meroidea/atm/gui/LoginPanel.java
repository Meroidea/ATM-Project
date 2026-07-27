package com.meroidea.atm.gui;

import com.meroidea.atm.model.Account;
import com.meroidea.atm.service.Bank;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The card shown when no customer is signed in. Collects an account number and
 * PIN, authenticates against the {@link Bank} and hands the account to a
 * callback on success.
 */
class LoginPanel extends JPanel {

    private static final int MAX_ATTEMPTS = 3;

    private final Bank bank;
    private final Consumer<Account> onSuccess;
    private final JTextField accountField = new JTextField(14);
    private final JPasswordField pinField = new JPasswordField(14);
    private final JLabel message = UiFactory.label(" ", Theme.BODY, Theme.DANGER);

    private int failedAttempts = 0;

    LoginPanel(Bank bank, Consumer<Account> onSuccess) {
        this.bank = bank;
        this.onSuccess = onSuccess;
        setBackground(Theme.BACKGROUND);
        setLayout(new GridBagLayout());
        buildForm();
    }

    private void buildForm() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.SURFACE);
        card.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(0, 0, 6, 0);
        card.add(UiFactory.label("MeroBank", Theme.TITLE, Theme.ACCENT), c);

        c.gridy++;
        c.insets = new Insets(0, 0, 24, 0);
        card.add(UiFactory.label("Secure ATM Terminal", Theme.BODY, Theme.TEXT_MUTED), c);

        c.gridwidth = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.insets = new Insets(8, 0, 4, 12);
        c.gridy++;
        card.add(UiFactory.label("Account number", Theme.BODY, Theme.TEXT), c);
        c.gridx = 1;
        style(accountField);
        card.add(accountField, c);

        c.gridx = 0;
        c.gridy++;
        card.add(UiFactory.label("PIN", Theme.BODY, Theme.TEXT), c);
        c.gridx = 1;
        style(pinField);
        card.add(pinField, c);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        c.insets = new Insets(20, 0, 8, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        JButton signIn = UiFactory.primaryButton("Sign in");
        signIn.addActionListener(e -> attemptLogin());
        card.add(signIn, c);

        c.gridy++;
        c.insets = new Insets(4, 0, 0, 0);
        message.setText("Demo login  ->  account 123456   PIN 0000");
        message.setForeground(Theme.TEXT_MUTED);
        card.add(message, c);

        pinField.addActionListener(e -> attemptLogin());
        accountField.addActionListener(e -> pinField.requestFocusInWindow());

        add(card);
    }

    private void style(JTextField field) {
        field.setPreferredSize(new Dimension(180, 34));
        field.setBackground(Theme.BACKGROUND);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        field.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    private void attemptLogin() {
        String number = accountField.getText().trim();
        String pin = new String(pinField.getPassword());
        Optional<Account> account = bank.authenticate(number, pin);
        if (account.isPresent()) {
            reset();
            onSuccess.accept(account.get());
            return;
        }
        failedAttempts++;
        pinField.setText("");
        if (failedAttempts >= MAX_ATTEMPTS) {
            message.setForeground(Theme.DANGER);
            message.setText("Too many failed attempts. Please contact your branch.");
            accountField.setEnabled(false);
            pinField.setEnabled(false);
        } else {
            message.setForeground(Theme.DANGER);
            message.setText("Incorrect details. Attempts remaining: " + (MAX_ATTEMPTS - failedAttempts));
        }
    }

    /** Restores the panel to a fresh state, ready for the next customer. */
    void reset() {
        failedAttempts = 0;
        accountField.setText("");
        pinField.setText("");
        accountField.setEnabled(true);
        pinField.setEnabled(true);
        message.setForeground(Theme.TEXT_MUTED);
        message.setText("Demo login  ->  account 123456   PIN 0000");
        accountField.requestFocusInWindow();
    }
}
