package com.hospital.dao;

import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * QueueDAO - Handles OPD queue and token operations
 */
public class QueueDAO {

    /** Add patient to queue, returns generated token number */
    public int addToQueue(int patientId, int doctorId) {
        int token = getNextToken();
        String sql = "INSERT INTO opd_queue (patient_id, token_number, doctor_id, status) VALUES (?, ?, ?, 'WAITING')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, patientId);
            ps.setInt(2, token);
            ps.setInt(3, doctorId);
            ps.executeUpdate();
            return token;

        } catch (SQLException e) {
            System.err.println("[DAO] addToQueue error: " + e.getMessage());
            return -1;
        }
    }

    /** Get next token number (max + 1 for today) */
    public int getNextToken() {
        String sql = "SELECT COALESCE(MAX(token_number), 0) + 1 FROM opd_queue WHERE DATE(created_at) = CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DAO] getNextToken error: " + e.getMessage());
        }
        return 1;
    }

    /** Get all queue entries for today (for admin/doctor view) */
    public List<String[]> getTodayQueue() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT q.id, q.token_number, p.full_name, p.phone, d.name AS doctor, q.status, q.created_at " +
                     "FROM opd_queue q " +
                     "JOIN patients p ON q.patient_id = p.id " +
                     "LEFT JOIN doctors d ON q.doctor_id = d.id " +
                     "WHERE DATE(q.created_at) = CURDATE() " +
                     "ORDER BY q.token_number";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("id"),
                    rs.getString("token_number"),
                    rs.getString("full_name"),
                    rs.getString("phone"),
                    rs.getString("doctor") == null ? "Not Assigned" : rs.getString("doctor"),
                    rs.getString("status"),
                    rs.getString("created_at")
                });
            }
        } catch (SQLException e) {
            System.err.println("[DAO] getTodayQueue error: " + e.getMessage());
        }
        return list;
    }

    /** Update queue status */
    public boolean updateStatus(int queueId, String status) {
        String sql = "UPDATE opd_queue SET status = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, queueId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[DAO] updateStatus error: " + e.getMessage());
            return false;
        }
    }

    /** Get queue ID for a patient (latest) */
    public int getQueueIdForPatient(int patientId) {
        String sql = "SELECT id FROM opd_queue WHERE patient_id = ? ORDER BY created_at DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DAO] getQueueIdForPatient error: " + e.getMessage());
        }
        return -1;
    }

    /** Count waiting patients today */
    public int countWaiting() {
        String sql = "SELECT COUNT(*) FROM opd_queue WHERE status='WAITING' AND DATE(created_at)=CURDATE()";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[DAO] countWaiting error: " + e.getMessage());
        }
        return 0;
    }
}
