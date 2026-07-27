package com.meroidea.atm.gui;

import com.meroidea.atm.model.Account;
import com.meroidea.atm.model.Transaction;
import com.meroidea.atm.util.MoneyFormatter;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * The ATM's display. It is a purely visual component: it reads the current
 * state from the {@link AtmController} and paints the matching screen, drawing
 * the context-sensitive soft-key labels flush with the physical keys.
 */
class AtmScreen extends JPanel {

    /** Vertical centres of the four soft-keys on each side, in this panel's space. */
    static final int[] SIDE_ROW_CENTERS = {70, 128, 186, 244};

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd MMM HH:mm");
    private static final int PAD = 22;

    private final AtmController controller;

    AtmScreen(AtmController controller) {
        this.controller = controller;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Display glass
        g2.setPaint(new GradientPaint(0, 0, Theme.SCREEN_TOP, 0, h, Theme.SCREEN_BOTTOM));
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));

        drawHeader(g2, w);
        drawSideLabels(g2, w, controller.leftLabels(), true);
        drawSideLabels(g2, w, controller.rightLabels(), false);
        drawBody(g2, w, h);

        g2.dispose();
    }

    private void drawHeader(Graphics2D g2, int w) {
        g2.setColor(Theme.BRAND);
        g2.setFont(Theme.SCREEN_TITLE);
        g2.drawString("MeroBank", PAD, 30);
        g2.setColor(Theme.SCREEN_MUTED);
        g2.setFont(Theme.SCREEN_SMALL);
        String tag = "ATM";
        int tw = g2.getFontMetrics().stringWidth(tag);
        g2.drawString(tag, w - PAD - tw, 28);
        g2.setColor(new Color(0x1C3A52));
        g2.fillRect(PAD, 40, w - 2 * PAD, 1);
    }

    private void drawSideLabels(Graphics2D g2, int w, String[] labels, boolean left) {
        g2.setFont(Theme.SIDE_LABEL);
        for (int i = 0; i < labels.length; i++) {
            String label = labels[i];
            if (label == null) {
                continue;
            }
            int y = SIDE_ROW_CENTERS[i];
            // connector notch at the very edge, pointing to the physical key
            g2.setColor(Theme.SCREEN_ACCENT);
            if (left) {
                g2.fillRect(0, y - 9, 6, 18);
            } else {
                g2.fillRect(w - 6, y - 9, 6, 18);
            }
            g2.setColor(Theme.SCREEN_TEXT);
            FontMetrics fm = g2.getFontMetrics();
            int ty = y + fm.getAscent() / 2 - 2;
            if (left) {
                g2.drawString(label, 14, ty);
            } else {
                g2.drawString(label, w - 14 - fm.stringWidth(label), ty);
            }
        }
    }

    private void drawBody(Graphics2D g2, int w, int h) {
        switch (controller.state()) {
            case WELCOME -> drawWelcome(g2, w, h);
            case ACCOUNT_ENTRY -> drawEntry(g2, w, h, controller.input(), false);
            case PIN_ENTRY -> drawEntry(g2, w, h, controller.input(), true);
            case MENU -> drawMenu(g2, w, h);
            case BALANCE -> drawBalance(g2, w, h);
            case DEPOSIT_AMOUNT, WITHDRAW_AMOUNT -> drawAmount(g2, w, h);
            case HISTORY -> drawHistory(g2, w, h);
            case RECEIPT -> drawReceipt(g2, w, h);
            case LOCKED -> drawNotice(g2, w, h, "Session locked", Theme.SCREEN_DANGER);
            case GOODBYE -> drawNotice(g2, w, h, "Goodbye", Theme.SCREEN_ACCENT);
        }
    }

    private void drawWelcome(Graphics2D g2, int w, int h) {
        centeredFit(g2, "Welcome", Theme.SCREEN_BIG, Theme.SCREEN_TEXT, h / 2 - 24);
        centered(g2, "Press ENTER to begin", Theme.SCREEN_BODY, Theme.SCREEN_MUTED, h / 2 + 6);
        centered(g2, "Demo  ·  account 123456  ·  PIN 0000", Theme.SCREEN_SMALL, Theme.SCREEN_MUTED, h - 30);
    }

    private void drawEntry(Graphics2D g2, int w, int h, String value, boolean masked) {
        wrapped(g2, controller.message(), Theme.SCREEN_BODY, Theme.SCREEN_TEXT, PAD, 78, w - 2 * PAD);
        String shown = masked ? "•".repeat(value.length()) : value;
        String field = shown.isEmpty() ? "_" : shown + "_";
        centeredFit(g2, field, Theme.SCREEN_BIG, Theme.SCREEN_ACCENT, h / 2 + 24);
        centered(g2, "Keypad to type · CLEAR to erase · ENTER to confirm",
                Theme.SCREEN_SMALL, Theme.SCREEN_MUTED, h - 24);
    }

    private void drawMenu(Graphics2D g2, int w, int h) {
        centered(g2, "Main Menu", Theme.SCREEN_TITLE, Theme.SCREEN_TEXT, 66);
        wrapped(g2, controller.message(), Theme.SCREEN_BODY, Theme.SCREEN_MUTED,
                w / 2 - 120, h - 44, 240);
    }

    private void drawBalance(Graphics2D g2, int w, int h) {
        Account account = controller.account();
        centered(g2, controller.message(), Theme.SCREEN_BODY, Theme.SCREEN_MUTED, h / 2 - 24);
        centeredFit(g2, account.formattedBalance(), Theme.SCREEN_BIG, Theme.SCREEN_ACCENT, h / 2 + 12);
        centered(g2, "Account holder: " + account.holderName(),
                Theme.SCREEN_SMALL, Theme.SCREEN_MUTED, h - 30);
    }

    private void drawAmount(Graphics2D g2, int w, int h) {
        centered(g2, controller.message(), Theme.SCREEN_BODY, Theme.SCREEN_TEXT, 78);
        centeredFit(g2, controller.typedAmountText(), Theme.SCREEN_BIG, Theme.SCREEN_ACCENT, h / 2 + 16);
        centered(g2, "Type amount, then ENTER", Theme.SCREEN_SMALL, Theme.SCREEN_MUTED, h - 24);
    }

    private void drawHistory(Graphics2D g2, int w, int h) {
        centered(g2, "Mini Statement", Theme.SCREEN_TITLE, Theme.SCREEN_TEXT, 62);
        List<Transaction> history = controller.account().history();
        g2.setFont(Theme.MONO);
        int y = 90;
        if (history.isEmpty()) {
            g2.setColor(Theme.SCREEN_MUTED);
            g2.drawString("No transactions yet.", PAD, y);
            return;
        }
        int shown = 0;
        for (Transaction t : history) {
            if (shown++ >= 6) {
                break;
            }
            g2.setColor(Theme.SCREEN_TEXT);
            String line = String.format("%s  %-14s %s",
                    t.timestamp().format(STAMP),
                    t.type().label(),
                    MoneyFormatter.format(t.balanceAfter()));
            g2.drawString(line, PAD, y);
            y += 22;
        }
    }

    private void drawReceipt(Graphics2D g2, int w, int h) {
        centeredFit(g2, controller.receiptTitle(), Theme.SCREEN_BIG, Theme.SCREEN_ACCENT, h / 2 - 20);
        centeredFit(g2, controller.receiptDetail(), Theme.SCREEN_BODY, Theme.SCREEN_TEXT, h / 2 + 12);
        centered(g2, controller.message(), Theme.SCREEN_SMALL, Theme.SCREEN_MUTED, h - 30);
    }

    private void drawNotice(Graphics2D g2, int w, int h, String title, Color colour) {
        centeredFit(g2, title, Theme.SCREEN_BIG, colour, h / 2 - 20);
        wrapped(g2, controller.message(), Theme.SCREEN_BODY, Theme.SCREEN_TEXT,
                w / 2 - 150, h / 2 + 16, 300);
        centered(g2, "Press ENTER to continue", Theme.SCREEN_SMALL, Theme.SCREEN_MUTED, h - 26);
    }

    // ----- text helpers -----

    private void centered(Graphics2D g2, String text, Font font, Color colour, int y) {
        g2.setFont(font);
        g2.setColor(colour);
        int tw = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, (getWidth() - tw) / 2, y);
    }

    /** Like {@link #centered} but shrinks the font until the text fits the display width. */
    private void centeredFit(Graphics2D g2, String text, Font font, Color colour, int y) {
        int maxWidth = getWidth() - 2 * PAD;
        Font fitted = font;
        while (fitted.getSize() > 11 && g2.getFontMetrics(fitted).stringWidth(text) > maxWidth) {
            fitted = fitted.deriveFont((float) fitted.getSize() - 1);
        }
        centered(g2, text, fitted, colour, y);
    }

    private void wrapped(Graphics2D g2, String text, Font font, Color colour, int x, int y, int maxWidth) {
        g2.setFont(font);
        g2.setColor(colour);
        FontMetrics fm = g2.getFontMetrics();
        StringBuilder line = new StringBuilder();
        int lineY = y;
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                g2.drawString(line.toString(), x, lineY);
                line = new StringBuilder(word);
                lineY += fm.getHeight();
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), x, lineY);
        }
    }
}
