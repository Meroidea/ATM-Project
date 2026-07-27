package com.meroidea.atm.gui;

import com.meroidea.atm.service.Bank;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.GridBagLayout;

/**
 * The top level window for the graphical ATM. It simply centres the
 * {@link AtmMachinePanel} — the machine itself contains all of the behaviour.
 */
public class ATMFrame extends JFrame {

    public ATMFrame(Bank bank) {
        super("MeroBank ATM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel backdrop = new JPanel(new GridBagLayout());
        backdrop.setBackground(new Color(0x070B14));
        AtmMachinePanel machine = new AtmMachinePanel(bank);
        backdrop.add(machine);

        setContentPane(backdrop);
        pack();
        setLocationRelativeTo(null);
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
