package com.hospital.ui;

import com.hospital.util.DBConnection;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * AdminLoginUI - Admin login screen
 */
public class AdminLoginUI extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel msgLabel;

    public AdminLoginUI() {
        setTitle("Admin Login");
        setSize(440, 420);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.WHITE);

        JPanel header = new JPanel();
        header.setBackground(UITheme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JLabel title = new JLabel("🛡️  Admin Login");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        header.add(title);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1;
        gbc.insets = new Insets(8, 0, 8, 0);

        gbc.gridy = 0; form.add(UITheme.fieldLabel("Admin Username"), gbc);
        usernameField = UITheme.styledTextField();
        usernameField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = 1; form.add(usernameField, gbc);

        gbc.gridy = 2; form.add(UITheme.fieldLabel("Password"), gbc);
        passwordField = UITheme.styledPasswordField();
        passwordField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = 3; form.add(passwordField, gbc);

        msgLabel = new JLabel(" ");
        msgLabel.setFont(UITheme.FONT_SMALL);
        msgLabel.setForeground(UITheme.DANGER);
        gbc.gridy = 4; form.add(msgLabel, gbc);

        JButton loginBtn = UITheme.primaryButton("Login as Admin");
        loginBtn.setBackground(UITheme.PRIMARY_DARK);
        loginBtn.setPreferredSize(new Dimension(0, 44));
        loginBtn.addActionListener(e -> handleLogin());
        gbc.gridy = 5; form.add(loginBtn, gbc);

        JButton backBtn = UITheme.outlineButton("← Patient Login");
        backBtn.setPreferredSize(new Dimension(0, 40));
        backBtn.addActionListener(e -> { dispose(); new LoginUI(); });
        gbc.gridy = 6; form.add(backBtn, gbc);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            msgLabel.setText("⚠  Please fill all fields.");
            return;
        }

        String sql = "SELECT * FROM admin_users WHERE username=? AND password=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                dispose();
                new AdminDashboardUI();
            } else {
                msgLabel.setText("✗  Invalid admin credentials.");
            }
        } catch (SQLException e) {
            msgLabel.setText("✗  Database error.");
        }
    }
}
