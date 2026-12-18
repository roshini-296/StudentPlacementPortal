package com.placement.dao;

import com.placement.model.User;
import com.placement.util.DBConnection;
import com.placement.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserDAO {

    public static String normalizeRole(String role) {
        if (role == null) return "STUDENT";
        String r = role.trim().toUpperCase();
        if ("ADMIN".equals(r) || "FACULTY".equals(r) || "STUDENT".equals(r)) {
            return r;
        }
        return "STUDENT";
    }

    public User authenticate(String email, String password) {
        String sql = "SELECT user_id, full_name, email, password_hash, role, department, cgpa, skills, resume_path, is_placed " +
                     "FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        return mapUser(rs);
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
        String sql = "INSERT INTO users (full_name, email, password_hash, role, department, cgpa, skills, resume_path, is_placed) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getFullName().trim());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, PasswordUtil.hashPassword(user.getPasswordHash()));
            ps.setString(4, role);
            ps.setString(5, (user.getDepartment() == null || user.getDepartment().isBlank())
                    ? ("STUDENT".equals(role) ? "CSE" : "T&P Cell")
                    : user.getDepartment().trim());
            ps.setDouble(6, "STUDENT".equals(role) ? user.getCgpa() : 0.0);
            ps.setString(7, user.getSkills() == null ? "" : user.getSkills().trim());
            ps.setString(8, "");
            ps.setBoolean(9, false);
            return ps.executeUpdate() > 0 ? "OK" : "DB_ERROR";
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                return "DUPLICATE";
            }
            return "DB_ERROR";
        }
    }

    public boolean updateProfileAndResume(int userId, double cgpa, String skills, String resumePath) {
        String sql = resumePath != null && !resumePath.isBlank()
                ? "UPDATE users SET cgpa = ?, skills = ?, resume_path = ? WHERE user_id = ?"
                : "UPDATE users SET cgpa = ?, skills = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, cgpa);
            ps.setString(2, skills == null ? "" : skills.trim());
            if (resumePath != null && !resumePath.isBlank()) {
                ps.setString(3, resumePath);
                ps.setInt(4, userId);
            } else {
                ps.setInt(3, userId);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<User> getAllStudents() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email, role, department, cgpa, skills, resume_path, is_placed " +
                     "FROM users WHERE UPPER(role) = 'STUDENT' ORDER BY user_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Map<String, int[]> getDepartmentPlacementStats() {
        Map<String, int[]> stats = new LinkedHashMap<>();
        String sql = "SELECT department, COUNT(*) AS total, " +
                     "SUM(CASE WHEN is_placed = 1 THEN 1 ELSE 0 END) AS placed_count " +
                     "FROM users WHERE UPPER(role) = 'STUDENT' GROUP BY department ORDER BY department";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String dept = rs.getString("department");
                int total = rs.getInt("total");
                int placedCount = rs.getInt("placed_count");
                stats.put(dept == null ? "Other" : dept, new int[]{total, placedCount});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setRole(normalizeRole(rs.getString("role")));
        user.setDepartment(rs.getString("department"));
        user.setCgpa(rs.getDouble("cgpa"));
        user.setSkills(rs.getString("skills"));
        user.setResumePath(rs.getString("resume_path"));
        user.setPlaced(rs.getBoolean("is_placed"));
        return user;
    }
}
