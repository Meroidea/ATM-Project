package com.meroidea.atm.gui;

import java.awt.Color;
import java.awt.Font;

/**
 * Shared colours and fonts for the graphical ATM so every part of the machine
 * keeps a consistent, hardware-inspired look.
 */
final class Theme {

    // Machine chassis
    static final Color CHASSIS_TOP = new Color(0x2B3550);
    static final Color CHASSIS_BOTTOM = new Color(0x151C2E);
    static final Color CHASSIS_EDGE = new Color(0x0A0F1C);
    static final Color BEZEL = new Color(0x0B0F1A);
    static final Color SLOT = new Color(0x090D18);
    static final Color BRAND = new Color(0x4F8CFF);

    // On-screen display
    static final Color SCREEN_TOP = new Color(0x0E2A3F);
    static final Color SCREEN_BOTTOM = new Color(0x08131F);
    static final Color SCREEN_TEXT = new Color(0xEAF4FF);
    static final Color SCREEN_MUTED = new Color(0x7FA6C4);
    static final Color SCREEN_ACCENT = new Color(0x37E0C8);
    static final Color SCREEN_WARN = new Color(0xFFB454);
    static final Color SCREEN_DANGER = new Color(0xFF6B6B);

    // Keys
    static final Color KEY = new Color(0x28324C);
    static final Color KEY_HOVER = new Color(0x36436A);
    static final Color KEY_TEXT = new Color(0xF5F7FF);
    static final Color KEY_CANCEL = new Color(0xE24A4A);
    static final Color KEY_CLEAR = new Color(0xE0B23A);
    static final Color KEY_ENTER = new Color(0x2FB56B);
    static final Color SIDE_KEY = new Color(0x1E2740);
    static final Color SIDE_KEY_HOVER = new Color(0x2C3A5F);

    static final Font BRAND_FONT = new Font("SansSerif", Font.BOLD, 30);
    static final Font SCREEN_TITLE = new Font("SansSerif", Font.BOLD, 20);
    static final Font SCREEN_BODY = new Font("SansSerif", Font.PLAIN, 16);
    static final Font SCREEN_BIG = new Font("SansSerif", Font.BOLD, 30);
    static final Font SCREEN_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    static final Font SIDE_LABEL = new Font("SansSerif", Font.BOLD, 13);
    static final Font MONO = new Font("Monospaced", Font.PLAIN, 13);
    static final Font KEY_FONT = new Font("SansSerif", Font.BOLD, 20);
    static final Font KEY_FONT_SMALL = new Font("SansSerif", Font.BOLD, 12);

    private Theme() {
    }
}
