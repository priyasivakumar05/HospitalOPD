package com.hospital.ui;

import com.hospital.dao.QueueDAO;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

/**
 * QueueStatusUI - View today's OPD queue
 */
public class QueueStatusUI extends JFrame {

    private final Patient patient;
    private final QueueDAO queueDAO = new QueueDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public QueueStatusUI(Patient patient) {
        this.patient = patient;
        setTitle("OPD Queue Status");
        setSize(850, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(UITheme.headerPanel("Queue Status", "Today's OPD patient queue"), BorderLayout.NORTH);

        // Table
        String[] cols = {"#", "Token", "Patient Name", "Phone", "Doctor", "Status", "Time"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(32);
        table.getTableHeader().setFont(UITheme.FONT_HEADING);
        table.getTableHeader().setBackground(UITheme.PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(UITheme.PRIMARY_LIGHT);
        table.setGridColor(UITheme.BORDER_COLOR);

        // Color rows by status
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                String status = (String) tableModel.getValueAt(row, 5);
                if (!sel) {
                    switch (status == null ? "" : status) {
                        case "WAITING":     c.setBackground(new Color(255, 250, 220)); break;
                        case "IN_PROGRESS": c.setBackground(new Color(220, 242, 255)); break;
                        case "COMPLETED":   c.setBackground(new Color(220, 255, 230)); break;
                        case "CANCELLED":   c.setBackground(new Color(255, 230, 230)); break;
                        default:            c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        loadQueue();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(16, 20, 0, 20));
        root.add(scrollPane, BorderLayout.CENTER);

        // Bottom
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        bottom.setBackground(UITheme.BG_LIGHT);
        JButton refreshBtn = UITheme.primaryButton("🔄  Refresh");
        JButton backBtn    = UITheme.outlineButton("← Dashboard");
        refreshBtn.addActionListener(e -> loadQueue());
        backBtn.addActionListener(e -> dispose());
        bottom.add(refreshBtn);
        bottom.add(backBtn);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void loadQueue() {
        tableModel.setRowCount(0);
        List<String[]> rows = queueDAO.getTodayQueue();
        int i = 1;
        for (String[] row : rows) {
            tableModel.addRow(new Object[]{i++, row[1], row[2], row[3], row[4], row[5], row[6]});
        }
    }
}
