package com.meroidea.atm.gui;

import java.awt.Color;
import java.awt.Font;

/**
 * Shared colours and fonts for the graphical terminal so every screen keeps a
 * consistent, modern look.
 */
final class Theme {

    static final Color BACKGROUND = new Color(0x0F1729);
    static final Color SURFACE = new Color(0x1B2440);
    static final Color ACCENT = new Color(0x4F8CFF);
    static final Color ACCENT_DARK = new Color(0x2F6BE0);
    static final Color SUCCESS = new Color(0x3DDC97);
    static final Color DANGER = new Color(0xFF6B6B);
    static final Color TEXT = new Color(0xF5F7FF);
    static final Color TEXT_MUTED = new Color(0x9AA4C2);

    static final Font TITLE = new Font("SansSerif", Font.BOLD, 26);
    static final Font HEADING = new Font("SansSerif", Font.BOLD, 18);
    static final Font BODY = new Font("SansSerif", Font.PLAIN, 15);
    static final Font BALANCE = new Font("SansSerif", Font.BOLD, 34);
    static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);

    private Theme() {
    }
}
