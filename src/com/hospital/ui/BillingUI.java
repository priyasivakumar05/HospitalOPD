package com.hospital.ui;

import com.hospital.dao.BillingDAO;
import com.hospital.dao.QueueDAO;
import com.hospital.model.Bill;
import com.hospital.model.Patient;
import com.hospital.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * BillingUI - OPD billing with real-time total calculation and receipt
 */
public class BillingUI extends JFrame {

    private final Patient patient;
    private final BillingDAO billingDAO = new BillingDAO();
    private final QueueDAO queueDAO     = new QueueDAO();

    private JTextField consultField, serviceField, medicineField, discountField;
    private JLabel totalLabel;
    private JComboBox<String> paymentModeBox;

    public BillingUI(Patient patient) {
        this.patient = patient;
        setTitle("OPD Billing");
        setSize(560, 620);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        root.add(UITheme.headerPanel("OPD Billing", "Generate bill for " + patient.getFullName()), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.weightx = 1;
        gbc.insets = new Insets(6, 0, 6, 0);

        // Patient info card
        JPanel infoCard = new JPanel(new GridLayout(2, 2, 8, 4));
        infoCard.setBackground(UITheme.PRIMARY_LIGHT);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY, 1, true),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        infoCard.add(infoLabel("Patient:"));
        infoCard.add(infoValue(patient.getFullName()));
        infoCard.add(infoLabel("Email:"));
        infoCard.add(infoValue(patient.getEmail()));
        gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(infoCard, gbc);

        // Billing fields
        gbc.gridwidth = 1;
        addBillingRow(form, gbc, "Consultation Fee (₹)", 1);
        consultField  = billingField("500.00");
        addFieldRow(form, gbc, consultField, 2);

        addBillingRow(form, gbc, "Service Charge (₹)", 3);
        serviceField  = billingField("100.00");
        addFieldRow(form, gbc, serviceField, 4);

        addBillingRow(form, gbc, "Medicine Charge (₹)", 5);
        medicineField = billingField("0.00");
        addFieldRow(form, gbc, medicineField, 6);

        addBillingRow(form, gbc, "Discount (₹)", 7);
        discountField = billingField("0.00");
        addFieldRow(form, gbc, discountField, 8);

        addBillingRow(form, gbc, "Payment Mode", 9);
        paymentModeBox = new JComboBox<>(new String[]{"CASH", "CARD", "UPI"});
        paymentModeBox.setFont(UITheme.FONT_INPUT);
        paymentModeBox.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = 10; gbc.gridwidth = 2;
        form.add(paymentModeBox, gbc);

        // Live total
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER_COLOR);
        gbc.gridy = 11;
        form.add(sep, gbc);

        totalLabel = new JLabel("Total Amount: ₹600.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        totalLabel.setForeground(UITheme.ACCENT_DARK);
        gbc.gridy = 12;
        form.add(totalLabel, gbc);

        // Auto-calculate on field change
        javax.swing.event.DocumentListener dl = new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { updateTotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { updateTotal(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateTotal(); }
        };
        consultField.getDocument().addDocumentListener(dl);
        serviceField.getDocument().addDocumentListener(dl);
        medicineField.getDocument().addDocumentListener(dl);
        discountField.getDocument().addDocumentListener(dl);

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnRow.setOpaque(false);
        JButton generateBtn = UITheme.successButton("Generate Bill");
        JButton backBtn     = UITheme.outlineButton("← Back");
        generateBtn.setPreferredSize(new Dimension(160, 44));
        generateBtn.addActionListener(e -> handleGenerateBill());
        backBtn.addActionListener(e -> dispose());
        btnRow.add(generateBtn);
        btnRow.add(backBtn);

        gbc.gridy = 13; gbc.insets = new Insets(14, 0, 0, 0);
        form.add(btnRow, gbc);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JTextField billingField(String defaultVal) {
        JTextField f = UITheme.styledTextField();
        f.setText(defaultVal);
        f.setPreferredSize(new Dimension(0, 40));
        return f;
    }

    private void addBillingRow(JPanel p, GridBagConstraints g, String label, int row) {
        g.gridy = row; g.gridwidth = 2;
        p.add(UITheme.fieldLabel(label), g);
    }

    private void addFieldRow(JPanel p, GridBagConstraints g, JTextField f, int row) {
        g.gridy = row; g.gridwidth = 2;
        p.add(f, g);
    }

    private JLabel infoLabel(String t) { JLabel l = new JLabel(t); l.setFont(UITheme.FONT_SMALL); l.setForeground(UITheme.TEXT_MUTED); return l; }
    private JLabel infoValue(String t) { JLabel l = new JLabel(t); l.setFont(UITheme.FONT_HEADING); l.setForeground(UITheme.TEXT_DARK); return l; }

    private void updateTotal() {
        try {
            double consult  = parseField(consultField);
            double service  = parseField(serviceField);
            double medicine = parseField(medicineField);
            double discount = parseField(discountField);
            double total    = (consult + service + medicine) - discount;
            totalLabel.setText(String.format("Total Amount: ₹%.2f", total));
            totalLabel.setForeground(total >= 0 ? UITheme.ACCENT_DARK : UITheme.DANGER);
        } catch (Exception ignored) {}
    }

    private double parseField(JTextField f) {
        try { return Double.parseDouble(f.getText().trim()); }
        catch (NumberFormatException e) { return 0.0; }
    }

    private void handleGenerateBill() {
        double consult  = parseField(consultField);
        double service  = parseField(serviceField);
        double medicine = parseField(medicineField);
        double discount = parseField(discountField);
        double total    = (consult + service + medicine) - discount;

        if (total < 0) {
            JOptionPane.showMessageDialog(this, "Discount cannot exceed total charges.", "Invalid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int queueId = queueDAO.getQueueIdForPatient(patient.getId());

        Bill bill = new Bill();
        bill.setPatientId(patient.getId());
        bill.setQueueId(queueId > 0 ? queueId : 0);
        bill.setConsultationFee(consult);
        bill.setServiceCharge(service);
        bill.setMedicineCharge(medicine);
        bill.setDiscount(discount);
        bill.setTotalAmount(total);
        bill.setPaymentStatus("PAID");
        bill.setPaymentMode((String) paymentModeBox.getSelectedItem());

        int billId = billingDAO.saveBill(bill);

        if (billId > 0) {
            // Update queue status to COMPLETED
            if (queueId > 0) queueDAO.updateStatus(queueId, "COMPLETED");
            showReceipt(billId, consult, service, medicine, discount, total);
        } else {
            JOptionPane.showMessageDialog(this, "Billing failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showReceipt(int billId, double consult, double service, double medicine, double discount, double total) {
        String date = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
        String receipt = String.format(
            "╔══════════════════════════════════╗\n" +
            "║      CAREPOINT OPD RECEIPT       ║\n" +
            "╠══════════════════════════════════╣\n" +
            "  Bill ID      : #%d\n" +
            "  Date         : %s\n" +
            "  Patient      : %s\n" +
            "  Email        : %s\n" +
            "  Payment Mode : %s\n" +
            "──────────────────────────────────\n" +
            "  Consultation : ₹%.2f\n" +
            "  Service      : ₹%.2f\n" +
            "  Medicine     : ₹%.2f\n" +
            "  Discount     : - ₹%.2f\n" +
            "──────────────────────────────────\n" +
            "  TOTAL AMOUNT : ₹%.2f\n" +
            "  Status       : PAID ✓\n" +
            "╚══════════════════════════════════╝\n" +
            "    Thank you for visiting CarePoint!",
            billId, date,
            patient.getFullName(), patient.getEmail(),
            paymentModeBox.getSelectedItem(),
            consult, service, medicine, discount, total
        );

        JTextArea ta = new JTextArea(receipt);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(new Color(250, 255, 250));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Bill Generated ✅", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
