package com.hospital.dao;

import com.hospital.model.Patient;
import com.hospital.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PatientDAO - Handles all database operations for patients
 */
public class PatientDAO {

    /** Register a new patient */
    public boolean registerPatient(Patient p) {
        String sql = "INSERT INTO patients (full_name, username, email, phone, age, gender, address, password) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getFullName());
            ps.setString(2, p.getUsername());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getPhone());
            ps.setInt(5, p.getAge());
            ps.setString(6, p.getGender());
            ps.setString(7, p.getAddress());
            ps.setString(8, p.getPassword());

            return ps.executeUpdate() > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.err.println("[DAO] Duplicate username/email: " + e.getMessage());
            return false;
        } catch (SQLException e) {
            System.err.println("[DAO] registerPatient error: " + e.getMessage());
            return false;
        }
    }

    /** Login: returns Patient if credentials match, else null */
    public Patient loginPatient(String email, String password) {
        String sql = "SELECT * FROM patients WHERE email = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            System.err.println("[DAO] loginPatient error: " + e.getMessage());
        }
        return null;
    }

    /** Check if email already exists */
    public boolean emailExists(String email) {
        String sql = "SELECT id FROM patients WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }

    /** Get patient by ID */
    public Patient getPatientById(int id) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[DAO] getPatientById error: " + e.getMessage());
        }
        return null;
    }

    /** Get all patients (for admin) */
    public List<Patient> getAllPatients() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY created_at DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[DAO] getAllPatients error: " + e.getMessage());
        }
        return list;
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setFullName(rs.getString("full_name"));
        p.setUsername(rs.getString("username"));
        p.setEmail(rs.getString("email"));
        p.setPhone(rs.getString("phone"));
        p.setAge(rs.getInt("age"));
        p.setGender(rs.getString("gender"));
        p.setAddress(rs.getString("address"));
        p.setPassword(rs.getString("password"));
        return p;
    }
}
