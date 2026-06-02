package com.hospital.ui;

import com.hospital.dao.QueueDAO;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * DoctorUI - View queue for doctor consultation
 */
public class DoctorUI extends JFrame {

    private final Patient patient;
    private final QueueDAO queueDAO = new QueueDAO();
    private DefaultTableModel tableModel;

    public DoctorUI(Patient patient) {
        this.patient = patient;
        setTitle("Doctor Panel");
        setSize(850, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(UITheme.headerPanel("Doctor Consultation Panel", "Manage patient consultations"), BorderLayout.NORTH);

        String[] cols = {"#", "Token", "Patient", "Phone", "Doctor", "Status", "Time"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(32);
        table.getTableHeader().setFont(UITheme.FONT_HEADING);
        table.getTableHeader().setBackground(UITheme.PRIMARY_DARK);
        table.getTableHeader().setForeground(Color.WHITE);

        loadQueue();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(16, 20, 0, 20));
        root.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        bottom.setBackground(UITheme.BG_LIGHT);

        JButton callNextBtn = UITheme.successButton("Call Next Patient");
        JButton refreshBtn  = UITheme.primaryButton("🔄  Refresh");
        JButton backBtn     = UITheme.outlineButton("← Back");

        callNextBtn.addActionListener(e -> {
            List<String[]> rows = queueDAO.getTodayQueue();
            for (String[] row : rows) {
                if ("WAITING".equals(row[5])) {
                    queueDAO.updateStatus(Integer.parseInt(row[0]), "IN_PROGRESS");
                    JOptionPane.showMessageDialog(this,
                        "Now calling: Token #" + row[1] + " - " + row[2],
                        "Next Patient", JOptionPane.INFORMATION_MESSAGE);
                    loadQueue();
                    return;
                }
            }
            JOptionPane.showMessageDialog(this, "No waiting patients.", "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
        });
        refreshBtn.addActionListener(e -> loadQueue());
        backBtn.addActionListener(e -> dispose());

        bottom.add(callNextBtn);
        bottom.add(refreshBtn);
        bottom.add(backBtn);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void loadQueue() {
        tableModel.setRowCount(0);
        int i = 1;
        for (String[] row : queueDAO.getTodayQueue()) {
            tableModel.addRow(new Object[]{i++, row[1], row[2], row[3], row[4], row[5], row[6]});
        }
    }
}
