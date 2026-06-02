package com.hospital.dao;

import com.hospital.model.Bill;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BillingDAO - Handles all billing database operations
 */
public class BillingDAO {

    /** Save a new bill and return generated bill ID */
    public int saveBill(Bill bill) {
        String sql = "INSERT INTO opd_billing (patient_id, queue_id, consultation_fee, service_charge, " +
                     "medicine_charge, discount, total_amount, payment_status, payment_mode) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bill.getPatientId());
            ps.setInt(2, bill.getQueueId());
            ps.setDouble(3, bill.getConsultationFee());
            ps.setDouble(4, bill.getServiceCharge());
            ps.setDouble(5, bill.getMedicineCharge());
            ps.setDouble(6, bill.getDiscount());
            ps.setDouble(7, bill.calculateTotal());
            ps.setString(8, bill.getPaymentStatus());
            ps.setString(9, bill.getPaymentMode());

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.err.println("[DAO] saveBill error: " + e.getMessage());
        }
        return -1;
    }

    /** Get all bills for admin report */
    public List<String[]> getAllBills() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT b.id, p.full_name, b.consultation_fee, b.service_charge, " +
                     "b.medicine_charge, b.discount, b.total_amount, b.payment_status, b.payment_mode, b.bill_date " +
                     "FROM opd_billing b " +
                     "JOIN patients p ON b.patient_id = p.id " +
                     "ORDER BY b.bill_date DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("id"),
                    rs.getString("full_name"),
                    String.format("%.2f", rs.getDouble("consultation_fee")),
                    String.format("%.2f", rs.getDouble("service_charge")),
                    String.format("%.2f", rs.getDouble("medicine_charge")),
                    String.format("%.2f", rs.getDouble("discount")),
                    String.format("%.2f", rs.getDouble("total_amount")),
                    rs.getString("payment_status"),
                    rs.getString("payment_mode"),
                    rs.getString("bill_date")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DAO] getAllBills error: " + e.getMessage());
        }
        return list;
    }

    /** Get total revenue today */
    public double getTodayRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM opd_billing " +
                     "WHERE payment_status='PAID' AND DATE(bill_date)=CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("[DAO] getTodayRevenue error: " + e.getMessage());
        }
        return 0.0;
    }

    /** Get total patients billed today */
    public int getTodayBillCount() {
        String sql = "SELECT COUNT(*) FROM opd_billing WHERE DATE(bill_date)=CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DAO] getTodayBillCount error: " + e.getMessage());
        }
        return 0;
    }

    /** Update payment status */
    public boolean updatePaymentStatus(int billId, String status) {
        String sql = "UPDATE opd_billing SET payment_status = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, billId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DAO] updatePaymentStatus error: " + e.getMessage());
            return false;
        }
    }
}
