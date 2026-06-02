package com.hospital.ui;

import com.hospital.dao.BillingDAO;
import com.hospital.dao.QueueDAO;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * DashboardUI - Patient dashboard with navigation cards
 */
public class DashboardUI extends JFrame {

    private final Patient patient;
    private final QueueDAO queueDAO   = new QueueDAO();
    private final BillingDAO billingDAO = new BillingDAO();

    public DashboardUI(Patient patient) {
        this.patient = patient;
        setTitle("Hospital OPD - Dashboard");
        setSize(900, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(UITheme.BG_LIGHT);

        // === TOP HEADER ===
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));

        JPanel headerLeft = new JPanel(new GridLayout(2, 1, 0, 4));
        headerLeft.setOpaque(false);

        JLabel greeting = new JLabel("🏥  CarePoint OPD System");
        greeting.setFont(UITheme.FONT_TITLE);
        greeting.setForeground(Color.WHITE);

        JLabel welcome = new JLabel("Welcome, " + patient.getFullName() + "  |  Token: #" + queueDAO.getNextToken() + " (next)");
        welcome.setFont(UITheme.FONT_BODY);
        welcome.setForeground(new Color(200, 220, 255));

        headerLeft.add(greeting);
        headerLeft.add(welcome);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(110, 36));
        logoutBtn.addActionListener(e -> { dispose(); new LoginUI(); });

        header.add(headerLeft, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // === STATS ROW ===
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setBackground(UITheme.BG_LIGHT);
        statsRow.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        statsRow.add(statCard("👥 Waiting Today", String.valueOf(queueDAO.countWaiting()), UITheme.PRIMARY));
        statsRow.add(statCard("💰 Revenue Today", "₹" + String.format("%.0f", billingDAO.getTodayRevenue()), UITheme.ACCENT));
        statsRow.add(statCard("📋 Bills Today", String.valueOf(billingDAO.getTodayBillCount()), UITheme.WARNING));

        // === NAVIGATION CARDS ===
        JPanel cardGrid = new JPanel(new GridLayout(2, 3, 16, 16));
        cardGrid.setBackground(UITheme.BG_LIGHT);
        cardGrid.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));

        cardGrid.add(navCard("🎫", "Get Token",       "Join the OPD queue and get your token number",      UITheme.PRIMARY,      e -> new TokenUI(patient)));
        cardGrid.add(navCard("📋", "Queue Status",    "View current OPD queue and waiting patients",        UITheme.ACCENT,       e -> new QueueStatusUI(patient)));
        cardGrid.add(navCard("👨‍⚕️", "Doctor Panel",    "View doctor availability and consultations",         UITheme.PRIMARY_DARK, e -> new DoctorUI(patient)));
        cardGrid.add(navCard("💳", "OPD Billing",     "Generate and view your OPD bill",                   UITheme.ACCENT_DARK,  e -> new BillingUI(patient)));
        cardGrid.add(navCard("👤", "My Profile",      "View and manage your profile information",           new Color(100,100,180), e -> new ProfileUI(patient)));
        cardGrid.add(navCard("🛡️", "Admin Panel",     "Admin: manage patients and billing reports",         UITheme.DANGER,       e -> { dispose(); new AdminLoginUI(); }));

        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BG_LIGHT);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(cardGrid, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("CarePoint Hospital OPD System v2.0  |  " + patient.getEmail(), SwingConstants.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel statCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(UITheme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, color),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_MUTED);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLbl.setForeground(color);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    @FunctionalInterface
    interface CardAction { void act(java.awt.event.ActionEvent e); }

    private JPanel navCard(String icon, String title, String desc, Color color, CardAction action) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UITheme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1, true),
            BorderFactory.createEmptyBorder(20, 20, 16, 20)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_HEADING);
        titleLbl.setForeground(color);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setFont(UITheme.FONT_SMALL);
        descLbl.setForeground(UITheme.TEXT_MUTED);

        JButton openBtn = UITheme.primaryButton("Open  →");
        openBtn.setBackground(color);
        openBtn.setPreferredSize(new Dimension(0, 34));
        openBtn.addActionListener(e -> action.act(e));

        card.add(iconLbl, BorderLayout.NORTH);
        JPanel mid = new JPanel(new GridLayout(2, 1, 0, 4));
        mid.setOpaque(false);
        mid.add(titleLbl);
        mid.add(descLbl);
        card.add(mid, BorderLayout.CENTER);
        card.add(openBtn, BorderLayout.SOUTH);

        return card;
    }
}
