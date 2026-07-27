package com.meroidea.atm.gui;

import com.meroidea.atm.service.Bank;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;

/**
 * The whole ATM rendered as a single machine: a moulded chassis with a screen,
 * four soft-keys down each side, a numeric keypad with CANCEL / CLEAR / ENTER,
 * and card and cash slots. Uses absolute positioning so every element lines up
 * like real hardware, and also accepts input from the physical keyboard.
 */
class AtmMachinePanel extends JPanel {

    private static final int MACHINE_W = 720;
    private static final int MACHINE_H = 700;

    private static final int SCREEN_X = 190;
    private static final int SCREEN_Y = 64;
    private static final int SCREEN_W = 340;
    private static final int SCREEN_H = 280;

    private final AtmController controller;
    private final AtmScreen screen;
    private final JButton[] leftKeys = new JButton[AtmController.SIDE_KEYS];
    private final JButton[] rightKeys = new JButton[AtmController.SIDE_KEYS];

    AtmMachinePanel(Bank bank) {
        this.controller = new AtmController(bank);
        this.screen = new AtmScreen(controller);

        setLayout(null);
        setPreferredSize(new Dimension(MACHINE_W, MACHINE_H));
        setBackground(Theme.CHASSIS_EDGE);

        placeScreen();
        placeSideKeys();
        placeKeypad();

        controller.setOnChange(this::refresh);
        installKeyboard();
        refresh();
    }

    private void placeScreen() {
        screen.setBounds(SCREEN_X, SCREEN_Y, SCREEN_W, SCREEN_H);
        add(screen);
    }

    private void placeSideKeys() {
        int leftX = SCREEN_X - 58 - 14;
        int rightX = SCREEN_X + SCREEN_W + 14;
        for (int i = 0; i < AtmController.SIDE_KEYS; i++) {
            int y = SCREEN_Y + AtmScreen.SIDE_ROW_CENTERS[i] - 17;

            JButton left = UiFactory.sideKey();
            left.setBounds(leftX, y, 58, 34);
            final int index = i;
            left.addActionListener(e -> controller.pressLeft(index));
            add(left);
            leftKeys[i] = left;

            JButton right = UiFactory.sideKey();
            right.setBounds(rightX, y, 58, 34);
            right.addActionListener(e -> controller.pressRight(index));
            add(right);
            rightKeys[i] = right;
        }
    }

    private void placeKeypad() {
        int top = SCREEN_Y + SCREEN_H + 34;
        int keyW = 62;
        int keyH = 46;
        int gap = 10;
        int numericX = (MACHINE_W - (3 * keyW + 2 * gap + 16 + 76)) / 2;

        String[][] grid = {
                {"1", "2", "3"},
                {"4", "5", "6"},
                {"7", "8", "9"},
                {"", "0", ""}
        };
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                String label = grid[r][c];
                if (label.isEmpty()) {
                    continue;
                }
                JButton key = UiFactory.digitKey(label);
                key.setBounds(numericX + c * (keyW + gap), top + r * (keyH + gap), keyW, keyH);
                char digit = label.charAt(0);
                key.addActionListener(e -> controller.pressDigit(digit));
                add(key);
            }
        }

        int funcX = numericX + 3 * keyW + 2 * gap + 16;
        int funcW = 76;
        int span = 4 * keyH + 3 * gap;
        int funcH = (span - 2 * 12) / 3;

        JButton cancel = UiFactory.functionKey("CANCEL", Theme.KEY_CANCEL);
        cancel.setBounds(funcX, top, funcW, funcH);
        cancel.addActionListener(e -> controller.pressCancel());
        add(cancel);

        JButton clear = UiFactory.functionKey("CLEAR", Theme.KEY_CLEAR);
        clear.setBounds(funcX, top + funcH + 12, funcW, funcH);
        clear.addActionListener(e -> controller.pressClear());
        add(clear);

        JButton enter = UiFactory.functionKey("ENTER", Theme.KEY_ENTER);
        enter.setBounds(funcX, top + 2 * (funcH + 12), funcW, funcH);
        enter.addActionListener(e -> controller.pressEnter());
        add(enter);
    }

    private void installKeyboard() {
        InputMap in = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        for (char d = '0'; d <= '9'; d++) {
            final char digit = d;
            String name = "digit-" + d;
            in.put(KeyStroke.getKeyStroke(d), name);
            in.put(KeyStroke.getKeyStroke("NUMPAD" + (d - '0')), name);
            am.put(name, action(() -> controller.pressDigit(digit)));
        }
        in.put(KeyStroke.getKeyStroke("ENTER"), "enter");
        am.put("enter", action(controller::pressEnter));
        in.put(KeyStroke.getKeyStroke("BACK_SPACE"), "clear");
        am.put("clear", action(controller::pressClear));
        in.put(KeyStroke.getKeyStroke("ESCAPE"), "cancel");
        am.put("cancel", action(controller::pressCancel));
    }

    private AbstractAction action(Runnable r) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }

    private void refresh() {
        String[] left = controller.leftLabels();
        String[] right = controller.rightLabels();
        for (int i = 0; i < AtmController.SIDE_KEYS; i++) {
            leftKeys[i].setEnabled(left[i] != null);
            rightKeys[i].setEnabled(right[i] != null);
        }
        screen.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // Chassis
        g2.setPaint(new GradientPaint(0, 0, Theme.CHASSIS_TOP, 0, h, Theme.CHASSIS_BOTTOM));
        g2.fillRoundRect(8, 8, w - 16, h - 16, 28, 28);
        g2.setColor(Theme.CHASSIS_EDGE);
        g2.drawRoundRect(8, 8, w - 16, h - 16, 28, 28);

        // Brand plate + status LED
        g2.setColor(Theme.BRAND);
        g2.setFont(Theme.BRAND_FONT);
        g2.drawString("MeroBank ATM", 40, 44);
        g2.setColor(Theme.SCREEN_ACCENT);
        g2.fillOval(w - 60, 26, 12, 12);
        g2.setColor(Theme.SCREEN_MUTED);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("IN SERVICE", w - 130, 36);

        // Screen bezel
        g2.setColor(Theme.BEZEL);
        g2.fillRoundRect(SCREEN_X - 16, SCREEN_Y - 16, SCREEN_W + 32, SCREEN_H + 32, 18, 18);

        // Card slot (right of keypad area) and cash dispenser (bottom)
        int slotY = SCREEN_Y + SCREEN_H + 34;
        g2.setColor(Theme.SLOT);
        int cardW = 96;
        g2.fillRoundRect(w - 60 - cardW, slotY, cardW, 20, 8, 8);
        g2.setColor(Theme.SCREEN_ACCENT);
        g2.fillRect(w - 60 - cardW + 10, slotY + 8, cardW - 20, 4);
        g2.setColor(Theme.SCREEN_MUTED);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString("INSERT CARD", w - 60 - cardW + 6, slotY + 34);

        int cashW = 260;
        int cashX = (w - cashW) / 2;
        int cashY = h - 60;
        g2.setColor(Theme.SLOT);
        g2.fillRoundRect(cashX, cashY, cashW, 26, 8, 8);
        g2.setColor(new Color(0x1C2C22));
        g2.fillRect(cashX + 12, cashY + 10, cashW - 24, 6);
        g2.setColor(Theme.SCREEN_MUTED);
        g2.drawString("CASH DISPENSER", cashX + cashW / 2 - 40, cashY + 42);

        g2.dispose();
    }
}
