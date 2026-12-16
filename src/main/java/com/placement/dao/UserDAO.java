package com.placement.dao;

import com.placement.model.User;
import com.placement.util.DBConnection;
import com.placement.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserDAO {
    // Returns: "OK" on success, "DUPLICATE" if email exists, or "DB_ERROR" on SQL failure
    public String registerStudent(User user) {
        String sql = "INSERT INTO users (full_name, email, password_hash, role, department, cgpa, skills) VALUES (?, ?, ?, 'STUDENT', ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordUtil.hashPassword(user.getPasswordHash()));
            ps.setString(4, user.getDepartment());
            ps.setDouble(5, user.getCgpa());
            ps.setString(6, user.getSkills());
            return ps.executeUpdate() > 0 ? "OK" : "DB_ERROR";
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                return "DUPLICATE";
            }
            return "DB_ERROR";
        }
    }

    public User authenticate(String email, String plainPassword) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verifyPassword(plainPassword, rs.getString("password_hash"))) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateProfileAndResume(int userId, double cgpa, String skills, String resumePath) {
        String sql = (resumePath != null)
                ? "UPDATE users SET cgpa=?, skills=?, resume_path=? WHERE user_id=?"
                : "UPDATE users SET cgpa=?, skills=? WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, cgpa);
            ps.setString(2, skills);
            if (resumePath != null) {
                ps.setString(3, resumePath);
                ps.setInt(4, userId);
            } else {
                ps.setInt(3, userId);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<User> getAllStudents() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'STUDENT' ORDER BY cgpa DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Map<String, Integer> getDepartmentPlacementStats() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String sql = "SELECT department, COUNT(*) AS placed_count FROM users WHERE role='STUDENT' AND is_placed=TRUE GROUP BY department";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("department"), rs.getInt("placed_count"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setRole(rs.getString("role"));
        u.setDepartment(rs.getString("department"));
        u.setCgpa(rs.getDouble("cgpa"));
        u.setSkills(rs.getString("skills"));
        u.setResumePath(rs.getString("resume_path"));
        u.setPlaced(rs.getBoolean("is_placed"));
        return u;
    }
}
