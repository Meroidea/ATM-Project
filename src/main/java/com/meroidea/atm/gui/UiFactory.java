package com.meroidea.atm.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Factory helpers that build consistently styled Swing widgets, keeping the
 * screen classes focused on layout rather than pixel level styling.
 */
final class UiFactory {

    private UiFactory() {
    }

    static JLabel label(String text, Font font, Color colour) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(colour);
        return label;
    }

    static JButton primaryButton(String text) {
        return button(text, Theme.ACCENT, Theme.ACCENT_DARK, Theme.TEXT);
    }

    static JButton subtleButton(String text) {
        return button(text, Theme.SURFACE, new Color(0x243056), Theme.TEXT);
    }

    private static JButton button(String text, Color background, Color hover, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(Theme.HEADING);
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 52));
        button.getModel().addChangeListener(e -> {
            if (button.getModel().isRollover()) {
                button.setBackground(hover);
            } else {
                button.setBackground(background);
            }
        });
        return button;
    }
}
