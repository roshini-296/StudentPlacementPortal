package com.placement.dao;

import com.placement.model.User;
import com.placement.util.DBConnection;
import com.placement.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String email, String password) {
        String sql = "SELECT user_id, full_name, email, password_hash, role, department, cgpa, skills, resume_path, placed " +
                     "FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        User user = new User();
                        user.setUserId(rs.getInt("user_id"));
                        user.setFullName(rs.getString("full_name"));
                        user.setEmail(rs.getString("email"));
                        user.setRole(normalizeRole(rs.getString("role")));
                        user.setDepartment(rs.getString("department"));
                        user.setCgpa(rs.getDouble("cgpa"));
                        user.setSkills(rs.getString("skills"));
                        user.setResumePath(rs.getString("resume_path"));
                        user.setPlaced(rs.getBoolean("placed"));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String registerStudent(User user) {
        user.setRole("STUDENT");
        return registerUser(user);
    }

    public String registerUser(User user) {
        String role = normalizeRole(user.getRole());
        String sql = "INSERT INTO users (full_name, email, password_hash, role, department, cgpa, skills, placed) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getFullName().trim());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, PasswordUtil.hashPassword(user.getPasswordHash()));
            ps.setString(4, role);
            ps.setString(5, user.getDepartment() == null || user.getDepartment().isBlank()
                    ? ("STUDENT".equals(role) ? "CSE" : "T&P Cell")
                    : user.getDepartment().trim());
            ps.setDouble(6, "STUDENT".equals(role) ? user.getCgpa() : 0.0);
            ps.setString(7, user.getSkills() == null ? "" : user.getSkills().trim());
            ps.setBoolean(8, false);
            return ps.executeUpdate() > 0 ? "OK" : "DB_ERROR";
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                return "DUPLICATE";
            }
            return "DB_ERROR";
        }
    }

    private String normalizeRole(String role) {
        if (role == null) return "STUDENT";
        String upper = role.trim().toUpperCase();
        if ("ADMIN".equals(upper) || "FACULTY".equals(upper) || "STUDENT".equals(upper)) {
            return upper;
        }
        return "STUDENT";
    }
}
