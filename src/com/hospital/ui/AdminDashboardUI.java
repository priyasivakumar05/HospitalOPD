package com.hospital.ui;

import com.hospital.dao.BillingDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.dao.QueueDAO;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * AdminDashboardUI - Admin panel with patients, queue, and billing tabs
 */
public class AdminDashboardUI extends JFrame {

    private final PatientDAO patientDAO   = new PatientDAO();
    private final QueueDAO queueDAO       = new QueueDAO();
    private final BillingDAO billingDAO   = new BillingDAO();

    public AdminDashboardUI() {
        setTitle("Admin Dashboard - CarePoint OPD");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // === HEADER ===
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));
        JLabel title = new JLabel("🛡️  Admin Dashboard  —  CarePoint OPD System");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(110, 36));
        logoutBtn.addActionListener(e -> { dispose(); new LoginUI(); });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // === STATS ===
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setBackground(UITheme.BG_LIGHT);
        statsRow.setBorder(BorderFactory.createEmptyBorder(16, 24, 8, 24));

        statsRow.add(adminStatCard("👥 Total Patients",      String.valueOf(patientDAO.getAllPatients().size()), UITheme.PRIMARY));
        statsRow.add(adminStatCard("⏳ Waiting Today",       String.valueOf(queueDAO.countWaiting()), UITheme.WARNING));
        statsRow.add(adminStatCard("📋 Bills Today",         String.valueOf(billingDAO.getTodayBillCount()), UITheme.ACCENT));
        statsRow.add(adminStatCard("💰 Revenue Today",       "₹" + String.format("%.0f", billingDAO.getTodayRevenue()), UITheme.DANGER));

        // === TABS ===
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_HEADING);

        tabs.addTab("👥  All Patients",  buildPatientsTab());
        tabs.addTab("📋  Today's Queue", buildQueueTab());
        tabs.addTab("💳  Billing Report", buildBillingTab());

        root.add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BG_LIGHT);
        center.add(statsRow, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel buildPatientsTab() {
        String[] cols = {"ID", "Full Name", "Username", "Email", "Phone", "Age", "Gender"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Patient p : patientDAO.getAllPatients()) {
            model.addRow(new Object[]{p.getId(), p.getFullName(), p.getUsername(),
                p.getEmail(), p.getPhone(), p.getAge(), p.getGender()});
        }
        return tableTab(model, e -> {
            model.setRowCount(0);
            for (Patient p : patientDAO.getAllPatients()) {
                model.addRow(new Object[]{p.getId(), p.getFullName(), p.getUsername(),
                    p.getEmail(), p.getPhone(), p.getAge(), p.getGender()});
            }
        });
    }

    private JPanel buildQueueTab() {
        String[] cols = {"Queue ID", "Token", "Patient Name", "Phone", "Doctor", "Status", "Time"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (String[] row : queueDAO.getTodayQueue()) {
            model.addRow(row);
        }
        return tableTab(model, e -> {
            model.setRowCount(0);
            for (String[] row : queueDAO.getTodayQueue()) model.addRow(row);
        });
    }

    private JPanel buildBillingTab() {
        String[] cols = {"Bill ID", "Patient", "Consult", "Service", "Medicine", "Discount", "Total", "Status", "Mode", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (String[] row : billingDAO.getAllBills()) {
            model.addRow(row);
        }
        return tableTab(model, e -> {
            model.setRowCount(0);
            for (String[] row : billingDAO.getAllBills()) model.addRow(row);
        });
    }

    @FunctionalInterface
    interface RefreshAction { void refresh(java.awt.event.ActionEvent e); }

    private JPanel tableTab(DefaultTableModel model, RefreshAction onRefresh) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BG_LIGHT);

        JTable table = new JTable(model);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(30);
        table.getTableHeader().setFont(UITheme.FONT_HEADING);
        table.getTableHeader().setBackground(UITheme.PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setAutoCreateRowSorter(true);
        table.setSelectionBackground(UITheme.PRIMARY_LIGHT);
        table.setGridColor(UITheme.BORDER_COLOR);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 16, 0, 16));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        bottom.setBackground(UITheme.BG_LIGHT);
        JButton refreshBtn = UITheme.primaryButton("🔄  Refresh");
        refreshBtn.addActionListener(e -> onRefresh.refresh(e));
        bottom.add(refreshBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel adminStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(UITheme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, color),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel t = new JLabel(title);
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 26));
        v.setForeground(color);
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }
}
