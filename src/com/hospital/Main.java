package com.hospital;

import com.hospital.ui.LoginUI;
import com.hospital.util.UITheme;

import javax.swing.*;

/**
 * Main - Entry point for Hospital OPD Billing System
 * Run this class to start the application
 */
public class Main {
    public static void main(String[] args) {
        UITheme.applyTheme();
        SwingUtilities.invokeLater(LoginUI::new);
    }
}
