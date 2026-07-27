package com.meroidea.atm.gui;

import com.meroidea.atm.model.Account;
import com.meroidea.atm.model.InsufficientFundsException;
import com.meroidea.atm.model.Transaction;
import com.meroidea.atm.util.InputParser;
import com.meroidea.atm.util.MoneyFormatter;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * The card shown once a customer is signed in. Presents the balance, action
 * buttons and a live transaction history.
 */
class DashboardPanel extends JPanel {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM HH:mm");

    private final Runnable onLogout;
    private final JLabel greeting = UiFactory.label("", Theme.HEADING, Theme.TEXT);
    private final JLabel balanceLabel = UiFactory.label("", Theme.BALANCE, Theme.SUCCESS);
    private final JTextArea historyArea = new JTextArea();

    private Account account;

    DashboardPanel(Runnable onLogout) {
        this.onLogout = onLogout;
        setBackground(Theme.BACKGROUND);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    /** Binds an account to the dashboard and refreshes every widget. */
    void show(Account account) {
        this.account = account;
        greeting.setText("Hello, " + account.holderName());
        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel left = new JPanel();
        left.setBackground(Theme.BACKGROUND);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(UiFactory.label("MeroBank", Theme.TITLE, Theme.ACCENT));
        left.add(greeting);
        header.add(left, BorderLayout.WEST);

        JButton logout = UiFactory.subtleButton("Sign out");
        logout.setPreferredSize(new Dimension(120, 40));
        logout.addActionListener(e -> onLogout.run());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(Theme.BACKGROUND);
        right.add(logout);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(24, 0));
        body.setBackground(Theme.BACKGROUND);
        body.add(buildLeftColumn(), BorderLayout.WEST);
        body.add(buildHistoryCard(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildLeftColumn() {
        JPanel column = new JPanel();
        column.setBackground(Theme.BACKGROUND);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));

        JPanel balanceCard = new JPanel();
        balanceCard.setLayout(new BoxLayout(balanceCard, BoxLayout.Y_AXIS));
        balanceCard.setBackground(Theme.SURFACE);
        balanceCard.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        balanceCard.setAlignmentX(LEFT_ALIGNMENT);
        balanceCard.add(UiFactory.label("Available balance", Theme.BODY, Theme.TEXT_MUTED));
        balanceCard.add(Box.createVerticalStrut(6));
        balanceCard.add(balanceLabel);
        balanceCard.setMaximumSize(new Dimension(320, 120));
        column.add(balanceCard);
        column.add(Box.createVerticalStrut(18));

        JPanel actions = new JPanel(new GridLayout(4, 1, 0, 12));
        actions.setBackground(Theme.BACKGROUND);
        actions.setMaximumSize(new Dimension(320, 260));

        JButton deposit = UiFactory.primaryButton("Deposit");
        deposit.addActionListener(e -> handleDeposit());
        JButton withdraw = UiFactory.primaryButton("Withdraw");
        withdraw.addActionListener(e -> handleWithdraw());
        JButton balance = UiFactory.subtleButton("Refresh balance");
        balance.addActionListener(e -> handleInquiry());
        JButton clear = UiFactory.subtleButton("New session");
        clear.addActionListener(e -> onLogout.run());

        actions.add(deposit);
        actions.add(withdraw);
        actions.add(balance);
        actions.add(clear);
        column.add(actions);
        return column;
    }

    private JScrollPane buildHistoryCard() {
        historyArea.setEditable(false);
        historyArea.setFont(Theme.MONO);
        historyArea.setBackground(Theme.SURFACE);
        historyArea.setForeground(Theme.TEXT);
        historyArea.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setPreferredSize(new Dimension(360, 320));
        return scroll;
    }

    private void handleDeposit() {
        BigDecimal amount = promptAmount("How much would you like to deposit?");
        if (amount == null) {
            return;
        }
        account.deposit(amount);
        refresh();
        toast("Deposited " + MoneyFormatter.format(amount) + ".");
    }

    private void handleWithdraw() {
        BigDecimal amount = promptAmount("How much would you like to withdraw?");
        if (amount == null) {
            return;
        }
        try {
            account.withdraw(amount);
            refresh();
            toast("Dispensed " + MoneyFormatter.format(amount) + ".");
        } catch (InsufficientFundsException ex) {
            error(ex.getMessage());
        }
    }

    private void handleInquiry() {
        account.recordInquiry();
        refresh();
        toast("Your balance is " + account.formattedBalance() + ".");
    }

    private BigDecimal promptAmount(String prompt) {
        String raw = JOptionPane.showInputDialog(this, prompt, "MeroBank", JOptionPane.PLAIN_MESSAGE);
        if (raw == null) {
            return null;
        }
        try {
            BigDecimal amount = InputParser.parseAmount(raw);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                error("Please enter an amount greater than zero.");
                return null;
            }
            return amount;
        } catch (NumberFormatException ex) {
            error("\"" + raw + "\" is not a valid amount.");
            return null;
        }
    }

    private void refresh() {
        balanceLabel.setText(account.formattedBalance());
        StringBuilder sb = new StringBuilder("Transaction history\n");
        sb.append("-".repeat(34)).append('\n');
        List<Transaction> history = account.history();
        if (history.isEmpty()) {
            sb.append("\nNo transactions yet.\n");
        } else {
            for (Transaction t : history) {
                sb.append(String.format("%s  %-15s%n", t.timestamp().format(STAMP), t.type().label()));
                if (t.amount().compareTo(BigDecimal.ZERO) > 0) {
                    sb.append(String.format("           %s%n", MoneyFormatter.format(t.amount())));
                }
                sb.append(String.format("           balance %s%n%n", MoneyFormatter.format(t.balanceAfter())));
            }
        }
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(0);
    }

    private void toast(String message) {
        JOptionPane.showMessageDialog(this, message, "MeroBank", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "MeroBank", JOptionPane.WARNING_MESSAGE);
    }
}
