package com.meroidea.atm.gui;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Builds the physical-looking buttons of the ATM: the soft-keys beside the
 * screen and the numeric / function keys of the keypad.
 */
final class UiFactory {

    private UiFactory() {
    }

    static JButton sideKey() {
        RoundedButton button = new RoundedButton("", Theme.SIDE_KEY, Theme.SIDE_KEY_HOVER, Theme.KEY_TEXT, 6);
        button.setPreferredSize(new Dimension(58, 34));
        return button;
    }

    static JButton digitKey(String text) {
        RoundedButton button = new RoundedButton(text, Theme.KEY, Theme.KEY_HOVER, Theme.KEY_TEXT, 12);
        button.setFont(Theme.KEY_FONT);
        return button;
    }

    static JButton functionKey(String text, Color base) {
        RoundedButton button = new RoundedButton(text, base, base.brighter(), Color.WHITE, 12);
        button.setFont(Theme.KEY_FONT_SMALL);
        return button;
    }

    /** A flat, rounded, hover-aware button drawn entirely by us. */
    private static final class RoundedButton extends JButton {

        private final Color base;
        private final Color hover;
        private final int radius;

        RoundedButton(String text, Color base, Color hover, Color foreground, int radius) {
            super(text);
            this.base = base;
            this.hover = hover;
            this.radius = radius;
            setForeground(foreground);
            setFont(Theme.KEY_FONT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            AbstractButton model = this;
            Color fill = base;
            if (model.getModel().isPressed()) {
                fill = hover.darker();
            } else if (model.getModel().isRollover()) {
                fill = hover;
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            // subtle top highlight for a moulded-key feel
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillRoundRect(0, 0, getWidth(), getHeight() / 2, radius, radius);

            String text = getText();
            if (text != null && !text.isEmpty()) {
                g2.setColor(getForeground());
                g2.setFont(getFont());
                Font f = getFont();
                int tw = g2.getFontMetrics(f).stringWidth(text);
                int th = g2.getFontMetrics(f).getAscent();
                g2.drawString(text, (getWidth() - tw) / 2, (getHeight() + th) / 2 - 2);
            }
            g2.dispose();
        }
    }
}
