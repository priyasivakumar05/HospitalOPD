package com.hospital.util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * UITheme - Centralized styling for the entire application
 * Provides consistent colors, fonts, and component styles
 */
public class UITheme {

    // === COLOR PALETTE ===
    public static final Color PRIMARY        = new Color(0, 102, 204);    // Blue
    public static final Color PRIMARY_DARK   = new Color(0, 71, 160);
    public static final Color PRIMARY_LIGHT  = new Color(230, 242, 255);
    public static final Color ACCENT         = new Color(0, 180, 120);    // Green
    public static final Color ACCENT_DARK    = new Color(0, 140, 90);
    public static final Color DANGER         = new Color(220, 53, 69);
    public static final Color WARNING        = new Color(255, 193, 7);
    public static final Color SUCCESS        = new Color(40, 167, 69);
    public static final Color WHITE          = Color.WHITE;
    public static final Color BG_LIGHT       = new Color(245, 247, 250);
    public static final Color TEXT_DARK      = new Color(33, 37, 41);
    public static final Color TEXT_MUTED     = new Color(108, 117, 125);
    public static final Color BORDER_COLOR   = new Color(206, 212, 218);
    public static final Color CARD_BG        = new Color(255, 255, 255);

    // === FONTS ===
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADING    = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT      = new Font("Segoe UI", Font.PLAIN, 13);

    // === BORDERS ===
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
    }

    // === COMPONENT BUILDERS ===

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(WHITE);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    public static JButton successButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(ACCENT);
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(DANGER);
        return btn;
    }

    public static JButton outlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(WHITE);
        btn.setForeground(PRIMARY);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(PRIMARY, 2, true));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    public static JTextField styledTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        field.setBackground(WHITE);
        return field;
    }

    public static JPasswordField styledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    public static JLabel titleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(PRIMARY);
        return lbl;
    }

    public static JLabel subtitleLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    public static JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_HEADING);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(cardBorder());
        return panel;
    }

    public static JPanel headerPanel(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titleLbl = new JLabel("🏥  " + title);
        titleLbl.setFont(FONT_TITLE);
        titleLbl.setForeground(WHITE);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_BODY);
        subLbl.setForeground(new Color(200, 220, 255));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);
        textPanel.add(titleLbl);
        textPanel.add(subLbl);
        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }

    /** Apply global Look and Feel settings */
    public static void applyTheme() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // fallback to default
        }
        UIManager.put("Button.arc", 10);
        UIManager.put("TextField.arc", 8);
    }
}
