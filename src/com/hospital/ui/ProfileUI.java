package com.hospital.ui;

import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * ProfileUI - View patient profile details
 */
public class ProfileUI extends JFrame {

    public ProfileUI(Patient patient) {
        setTitle("My Profile");
        setSize(460, 480);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI(patient);
        setVisible(true);
    }

    private void buildUI(Patient p) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(UITheme.headerPanel("My Profile", "Your registered information"), BorderLayout.NORTH);

        JPanel card = new JPanel(new GridLayout(0, 2, 12, 14));
        card.setBackground(UITheme.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        String[][] fields = {
            {"👤  Full Name",    p.getFullName()},
            {"🔑  Username",     p.getUsername()},
            {"📧  Email",        p.getEmail()},
            {"📱  Phone",        p.getPhone()},
            {"🎂  Age",          String.valueOf(p.getAge())},
            {"⚧  Gender",       p.getGender()},
            {"🏠  Address",      p.getAddress() == null || p.getAddress().isEmpty() ? "N/A" : p.getAddress()}
        };

        for (String[] row : fields) {
            JLabel label = new JLabel(row[0]);
            label.setFont(UITheme.FONT_HEADING);
            label.setForeground(UITheme.TEXT_MUTED);

            JLabel value = new JLabel(row[1]);
            value.setFont(UITheme.FONT_BODY);
            value.setForeground(UITheme.TEXT_DARK);

            card.add(label);
            card.add(value);
        }

        JButton closeBtn = UITheme.outlineButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(UITheme.BG_LIGHT);
        btnPanel.add(closeBtn);

        root.add(card, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }
}
