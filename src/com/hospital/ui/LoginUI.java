package com.hospital.ui;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginUI - Enhanced patient login screen
 */
public class LoginUI extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel msgLabel;
    private final PatientDAO patientDAO = new PatientDAO();

    public LoginUI() {
        UITheme.applyTheme();
        setTitle("Hospital OPD - Patient Login");
        setSize(900, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // === LEFT PANEL (branding) ===
        JPanel left = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY_DARK, 0, getHeight(), UITheme.PRIMARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        left.setLayout(new GridBagLayout());
        left.setPreferredSize(new Dimension(340, 560));

        JPanel brandPanel = new JPanel();
        brandPanel.setOpaque(false);
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel("🏥", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("CarePoint OPD", SwingConstants.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("<html><center>Smart Hospital<br>Patient Management</center></html>", SwingConstants.CENTER);
        tagline.setFont(UITheme.FONT_BODY);
        tagline.setForeground(new Color(200, 220, 255));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandPanel.add(icon);
        brandPanel.add(Box.createVerticalStrut(16));
        brandPanel.add(title);
        brandPanel.add(Box.createVerticalStrut(8));
        brandPanel.add(tagline);
        left.add(brandPanel);

        // === RIGHT PANEL (form) ===
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UITheme.WHITE);
        right.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0; gbc.weightx = 1;

        JLabel heading = new JLabel("Welcome Back 👋");
        heading.setFont(UITheme.FONT_TITLE);
        heading.setForeground(UITheme.TEXT_DARK);
        gbc.gridy = 0;
        right.add(heading, gbc);

        JLabel sub = new JLabel("Sign in to your patient account");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        right.add(sub, gbc);

        gbc.gridy = 2;
        right.add(Box.createVerticalStrut(10), gbc);

        gbc.gridy = 3;
        right.add(UITheme.fieldLabel("Email Address"), gbc);

        emailField = UITheme.styledTextField();
        emailField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = 4;
        right.add(emailField, gbc);

        gbc.gridy = 5;
        right.add(UITheme.fieldLabel("Password"), gbc);

        passwordField = UITheme.styledPasswordField();
        passwordField.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = 6;
        right.add(passwordField, gbc);

        msgLabel = new JLabel(" ");
        msgLabel.setFont(UITheme.FONT_SMALL);
        msgLabel.setForeground(UITheme.DANGER);
        gbc.gridy = 7;
        right.add(msgLabel, gbc);

        JButton loginBtn = UITheme.primaryButton("Login  →");
        loginBtn.setPreferredSize(new Dimension(0, 44));
        loginBtn.addActionListener(e -> handleLogin());
        gbc.gridy = 8;
        right.add(loginBtn, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER_COLOR);
        gbc.gridy = 9;
        right.add(sep, gbc);

        JPanel regRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        regRow.setOpaque(false);
        JLabel regText = new JLabel("New patient?");
        regText.setFont(UITheme.FONT_BODY);
        regText.setForeground(UITheme.TEXT_MUTED);

        JButton regBtn = new JButton("Register here");
        regBtn.setFont(UITheme.FONT_BUTTON);
        regBtn.setForeground(UITheme.PRIMARY);
        regBtn.setBackground(null);
        regBtn.setBorderPainted(false);
        regBtn.setContentAreaFilled(false);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regBtn.addActionListener(e -> { dispose(); new RegisterUI(); });

        JButton adminBtn = new JButton("Admin Login");
        adminBtn.setFont(UITheme.FONT_SMALL);
        adminBtn.setForeground(UITheme.TEXT_MUTED);
        adminBtn.setBackground(null);
        adminBtn.setBorderPainted(false);
        adminBtn.setContentAreaFilled(false);
        adminBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        adminBtn.addActionListener(e -> { dispose(); new AdminLoginUI(); });

        regRow.add(regText);
        regRow.add(regBtn);
        gbc.gridy = 10;
        right.add(regRow, gbc);

        gbc.gridy = 11;
        right.add(adminBtn, gbc);

        // Enter key login
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        });

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            msgLabel.setText("⚠  Please fill in all fields.");
            return;
        }

        Patient patient = patientDAO.loginPatient(email, password);
        if (patient != null) {
            msgLabel.setForeground(UITheme.SUCCESS);
            msgLabel.setText("✓  Login successful! Redirecting...");
            Timer timer = new Timer(800, e -> {
                dispose();
                new DashboardUI(patient);
            });
            timer.setRepeats(false);
            timer.start();
        } else {
            msgLabel.setForeground(UITheme.DANGER);
            msgLabel.setText("✗  Invalid email or password.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginUI::new);
    }
}
