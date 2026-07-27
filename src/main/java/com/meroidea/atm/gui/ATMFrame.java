package com.meroidea.atm.gui;

import com.meroidea.atm.service.Bank;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Dimension;

/**
 * The top level window for the graphical ATM. It swaps between the login and
 * dashboard cards using a {@link CardLayout}.
 */
public class ATMFrame extends JFrame {

    private static final String LOGIN = "login";
    private static final String DASHBOARD = "dashboard";

    private final CardLayout cards = new CardLayout();
    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;

    public ATMFrame(Bank bank) {
        super("MeroBank ATM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 520));
        setLayout(cards);

        dashboardPanel = new DashboardPanel(this::showLogin);
        loginPanel = new LoginPanel(bank, account -> {
            dashboardPanel.show(account);
            cards.show(getContentPane(), DASHBOARD);
        });

        add(loginPanel, LOGIN);
        add(dashboardPanel, DASHBOARD);
        cards.show(getContentPane(), LOGIN);

        pack();
        setLocationRelativeTo(null);
    }

    private void showLogin() {
        loginPanel.reset();
        cards.show(getContentPane(), LOGIN);
    }

    /**
     * Launches the graphical terminal on the Swing event dispatch thread.
     *
     * @param bank the bank whose accounts the terminal will serve.
     */
    public static void launch(Bank bank) {
        SwingUtilities.invokeLater(() -> new ATMFrame(bank).setVisible(true));
    }
}
