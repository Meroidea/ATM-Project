package com.meroidea.atm;

import com.meroidea.atm.cli.ConsoleATM;
import com.meroidea.atm.gui.ATMFrame;
import com.meroidea.atm.service.Bank;

import java.awt.GraphicsEnvironment;
import java.util.Scanner;

/**
 * Application entry point.
 *
 * <p>By default the graphical terminal is launched. Passing {@code --cli}
 * (or running on a headless machine) starts the text based terminal instead.
 *
 * <pre>
 *   java com.meroidea.atm.Main         # graphical terminal
 *   java com.meroidea.atm.Main --cli   # console terminal
 * </pre>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Bank bank = Bank.withDemoData();

        boolean forceCli = args.length > 0 && args[0].equalsIgnoreCase("--cli");
        if (forceCli || GraphicsEnvironment.isHeadless()) {
            try (Scanner scanner = new Scanner(System.in)) {
                new ConsoleATM(bank, scanner).run();
            }
        } else {
            ATMFrame.launch(bank);
        }
    }
}
