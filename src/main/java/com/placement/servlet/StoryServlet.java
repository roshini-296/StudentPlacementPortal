package com.placement.servlet;

import com.placement.model.User;
import com.placement.util.DBConnection;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/api/stories")
public class StoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String statusFilter = req.getParameter("status");
        boolean filter = "APPROVED".equalsIgnoreCase(statusFilter) || "PENDING".equalsIgnoreCase(statusFilter);

        String sql = "SELECT s.story_id, s.user_id, u.full_name, u.department, s.company, s.role_offered, " +
                     "s.package_lpa, s.experience_text, s.status " +
                     "FROM success_stories s JOIN users u ON s.user_id = u.user_id " +
                     (filter ? "WHERE UPPER(s.status) = ? " : "") +
                     "ORDER BY s.story_id DESC";

        StringBuilder sb = new StringBuilder("[");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (filter) ps.setString(1, statusFilter.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) sb.append(",");
                    first = false;
                    sb.append("{")
                      .append("\"id\":").append(rs.getInt("story_id")).append(",")
                      .append("\"studentName\":\"").append(esc(rs.getString("full_name"))).append("\",")
                      .append("\"dept\":\"").append(esc(rs.getString("department"))).append("\",")
                      .append("\"company\":\"").append(esc(rs.getString("company"))).append("\",")
                      .append("\"role\":\"").append(esc(rs.getString("role_offered"))).append("\",")
                      .append("\"packageLpa\":").append(rs.getDouble("package_lpa")).append(",")
                      .append("\"text\":\"").append(esc(rs.getString("experience_text"))).append("\",")
                      .append("\"status\":\"").append(esc(rs.getString("status"))).append("\"")
                      .append("}");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"DB error\"}");
            return;
        }
        sb.append("]");
        resp.getWriter().write(sb.toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }

        String company = req.getParameter("company");
        String role = req.getParameter("role");
        double pkg = Double.parseDouble(req.getParameter("packageLpa"));
        String text = req.getParameter("text");

        String sql = "INSERT INTO success_stories (user_id, company, role_offered, package_lpa, experience_text, status) " +
                     "VALUES (?, ?, ?, ?, ?, 'PENDING')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, user.getUserId());
            ps.setString(2, company.trim());
            ps.setString(3, role.trim());
            ps.setDouble(4, pkg);
            ps.setString(5, text.trim());
            ps.executeUpdate();
            resp.getWriter().write("{\"ok\":true,\"status\":\"PENDING\"}");
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"DB insert failed\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            resp.getWriter().write("{\"error\":\"Admin only\"}");
            return;
        }

        int storyId = Integer.parseInt(req.getParameter("storyId"));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE success_stories SET status = 'APPROVED' WHERE story_id = ?")) {
            ps.setInt(1, storyId);
            int rows = ps.executeUpdate();
            resp.getWriter().write("{\"ok\":" + (rows > 0) + "}");
        } catch (SQLException e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"DB update failed\"}");
        }
    }

    private String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
