package com.hospital.ui;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * RegisterUI - Enhanced patient registration screen
 */
public class RegisterUI extends JFrame {

    private JTextField nameField, usernameField, emailField, phoneField, ageField;
    private JPasswordField passwordField, confirmPasswordField;
    private JComboBox<String> genderBox;
    private JTextArea addressArea;
    private JLabel msgLabel;
    private final PatientDAO patientDAO = new PatientDAO();

    public RegisterUI() {
        setTitle("Hospital OPD - Patient Registration");
        setSize(650, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);

        // Header
        root.add(UITheme.headerPanel("Patient Registration", "Create your OPD account"), BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.weightx = 0.5;

        // Row 1: Full Name + Username
        addFormRow(form, gbc, "Full Name *", "Username *", 0);
        nameField = UITheme.styledTextField();
        usernameField = UITheme.styledTextField();
        addFieldRow(form, gbc, nameField, usernameField, 1);

        // Row 2: Email + Phone
        addFormRow(form, gbc, "Email Address *", "Phone Number *", 2);
        emailField = UITheme.styledTextField();
        phoneField = UITheme.styledTextField();
        addFieldRow(form, gbc, emailField, phoneField, 3);

        // Row 3: Age + Gender
        addFormRow(form, gbc, "Age *", "Gender *", 4);
        ageField = UITheme.styledTextField();
        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderBox.setFont(UITheme.FONT_INPUT);
        addFieldRow(form, gbc, ageField, genderBox, 5);

        // Row 4: Password + Confirm
        addFormRow(form, gbc, "Password *", "Confirm Password *", 6);
        passwordField = UITheme.styledPasswordField();
        confirmPasswordField = UITheme.styledPasswordField();
        addFieldRow(form, gbc, passwordField, confirmPasswordField, 7);

        // Row 5: Address (full width)
        gbc.gridy = 8; gbc.gridx = 0; gbc.gridwidth = 2;
        form.add(UITheme.fieldLabel("Address"), gbc);

        gbc.gridy = 9;
        addressArea = new JTextArea(3, 1);
        addressArea.setFont(UITheme.FONT_INPUT);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(addressArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        form.add(scroll, gbc);

        // Message Label
        msgLabel = new JLabel(" ");
        msgLabel.setFont(UITheme.FONT_SMALL);
        msgLabel.setForeground(UITheme.DANGER);
        gbc.gridy = 10; gbc.gridwidth = 2;
        form.add(msgLabel, gbc);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);
        JButton registerBtn = UITheme.successButton("Register");
        JButton loginBtn    = UITheme.outlineButton("Back to Login");
        registerBtn.addActionListener(e -> handleRegister());
        loginBtn.addActionListener(e -> { dispose(); new LoginUI(); });
        btnPanel.add(registerBtn);
        btnPanel.add(loginBtn);

        gbc.gridy = 11;
        form.add(btnPanel, gbc);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        root.add(formScroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addFormRow(JPanel p, GridBagConstraints g, String l1, String l2, int row) {
        g.gridy = row; g.gridx = 0; g.gridwidth = 1;
        p.add(UITheme.fieldLabel(l1), g);
        g.gridx = 1;
        p.add(UITheme.fieldLabel(l2), g);
    }

    private void addFieldRow(JPanel p, GridBagConstraints g, Component c1, Component c2, int row) {
        c1.setPreferredSize(new Dimension(0, 38));
        c2.setPreferredSize(new Dimension(0, 38));
        g.gridy = row; g.gridx = 0; g.gridwidth = 1;
        p.add(c1, g);
        g.gridx = 1;
        p.add(c2, g);
    }

    private void handleRegister() {
        String name     = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String ageStr   = ageField.getText().trim();
        String gender   = (String) genderBox.getSelectedItem();
        String address  = addressArea.getText().trim();
        String pass     = new String(passwordField.getPassword());
        String confirm  = new String(confirmPasswordField.getPassword());

        // Validation
        if (name.isEmpty() || username.isEmpty() || email.isEmpty() || phone.isEmpty() || ageStr.isEmpty() || pass.isEmpty()) {
            showMsg("⚠  Please fill in all required fields (*)", false);
            return;
        }
        if (!email.matches("^[\\w._%+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showMsg("⚠  Invalid email address.", false);
            return;
        }
        if (!phone.matches("\\d{10}")) {
            showMsg("⚠  Phone number must be 10 digits.", false);
            return;
        }
        if (!pass.equals(confirm)) {
            showMsg("⚠  Passwords do not match.", false);
            return;
        }
        if (pass.length() < 6) {
            showMsg("⚠  Password must be at least 6 characters.", false);
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 1 || age > 120) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showMsg("⚠  Enter a valid age (1–120).", false);
            return;
        }

        if (patientDAO.emailExists(email)) {
            showMsg("⚠  Email already registered. Please login.", false);
            return;
        }

        Patient p = new Patient(name, username, email, phone, age, gender, address, pass);
        boolean success = patientDAO.registerPatient(p);

        if (success) {
            showMsg("✓  Registration successful!", true);
            JOptionPane.showMessageDialog(this,
                "Registration successful!\nYou can now login with your email and password.",
                "Welcome to CarePoint OPD", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginUI();
        } else {
            showMsg("✗  Registration failed. Username or email may already exist.", false);
        }
    }

    private void showMsg(String msg, boolean success) {
        msgLabel.setText(msg);
        msgLabel.setForeground(success ? UITheme.SUCCESS : UITheme.DANGER);
    }
}
