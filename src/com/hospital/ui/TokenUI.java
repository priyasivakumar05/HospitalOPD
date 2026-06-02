package com.hospital.ui;

import com.hospital.dao.QueueDAO;
import com.hospital.model.Patient;
import com.hospital.util.DBConnection;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TokenUI - Get OPD token and join queue
 */
public class TokenUI extends JFrame {

    private final Patient patient;
    private final QueueDAO queueDAO = new QueueDAO();
    private JComboBox<String> doctorBox;
    private int[] doctorIds;

    public TokenUI(Patient patient) {
        this.patient = patient;
        setTitle("Get OPD Token");
        setSize(500, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(UITheme.headerPanel("OPD Token", "Join the queue and get your token number"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(UITheme.WHITE);
        center.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0; gbc.weightx = 1;

        // Token preview
        int nextToken = queueDAO.getNextToken();
        JPanel tokenCard = new JPanel(new BorderLayout(0, 6));
        tokenCard.setBackground(UITheme.PRIMARY_LIGHT);
        tokenCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY, 2, true),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        JLabel tokenNum = new JLabel("Token #" + nextToken, SwingConstants.CENTER);
        tokenNum.setFont(new Font("Segoe UI", Font.BOLD, 40));
        tokenNum.setForeground(UITheme.PRIMARY);

        JLabel tokenSub = new JLabel("Your estimated token number", SwingConstants.CENTER);
        tokenSub.setFont(UITheme.FONT_SMALL);
        tokenSub.setForeground(UITheme.TEXT_MUTED);

        tokenCard.add(tokenNum, BorderLayout.CENTER);
        tokenCard.add(tokenSub, BorderLayout.SOUTH);

        gbc.gridy = 0;
        center.add(tokenCard, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(18, 0, 6, 0);
        center.add(UITheme.fieldLabel("Select Doctor"), gbc);

        // Load doctors
        List<String> doctorNames = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();
        doctorNames.add("-- Select Doctor --");
        ids.add(-1);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, specialization FROM doctors WHERE available=1")) {
            while (rs.next()) {
                doctorNames.add(rs.getString("name") + " (" + rs.getString("specialization") + ")");
                ids.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            System.err.println("[TokenUI] Error loading doctors: " + e.getMessage());
        }
        doctorIds = ids.stream().mapToInt(Integer::intValue).toArray();
        doctorBox = new JComboBox<>(doctorNames.toArray(new String[0]));
        doctorBox.setFont(UITheme.FONT_INPUT);
        doctorBox.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 8, 0);
        center.add(doctorBox, gbc);

        JPanel waitInfo = new JPanel(new GridLayout(1, 2, 10, 0));
        waitInfo.setOpaque(false);

        JLabel waitLabel = new JLabel("⏳ Patients waiting today: " + queueDAO.countWaiting());
        waitLabel.setFont(UITheme.FONT_SMALL);
        waitLabel.setForeground(UITheme.TEXT_MUTED);

        waitInfo.add(waitLabel);
        gbc.gridy = 3;
        center.add(waitInfo, gbc);

        JButton getTokenBtn = UITheme.primaryButton("Get Token Number");
        getTokenBtn.setPreferredSize(new Dimension(0, 44));
        getTokenBtn.addActionListener(e -> handleGetToken());
        gbc.gridy = 4; gbc.insets = new Insets(14, 0, 8, 0);
        center.add(getTokenBtn, gbc);

        JButton backBtn = UITheme.outlineButton("← Back to Dashboard");
        backBtn.setPreferredSize(new Dimension(0, 40));
        backBtn.addActionListener(e -> dispose());
        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 0, 0);
        center.add(backBtn, gbc);

        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleGetToken() {
        int doctorIndex = doctorBox.getSelectedIndex();
        if (doctorIndex == 0) {
            JOptionPane.showMessageDialog(this, "Please select a doctor.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int doctorId = doctorIds[doctorIndex];
        int token = queueDAO.addToQueue(patient.getId(), doctorId);

        if (token > 0) {
            String message = String.format(
                "✅ Token Generated Successfully!\n\n" +
                "Patient: %s\n" +
                "Token Number: #%d\n" +
                "Doctor: %s\n" +
                "Status: WAITING\n\n" +
                "Please wait until your token is called.",
                patient.getFullName(), token,
                doctorBox.getSelectedItem()
            );
            JOptionPane.showMessageDialog(this, message, "Token Confirmed 🎫", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to generate token. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
