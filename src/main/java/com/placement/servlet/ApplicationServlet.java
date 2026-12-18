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

@WebServlet("/api/applications")
public class ApplicationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }

        String scope = req.getParameter("scope");
        boolean all = ("ADMIN".equalsIgnoreCase(user.getRole()) || "FACULTY".equalsIgnoreCase(user.getRole()))
                && "all".equalsIgnoreCase(scope);

        String sql = all
                ? "SELECT a.application_id, a.user_id, a.drive_id, a.status, u.full_name, u.department, u.cgpa, j.company, j.role_title, j.ctc_lpa " +
                  "FROM applications a JOIN users u ON a.user_id = u.user_id JOIN job_drives j ON a.drive_id = j.drive_id ORDER BY a.applied_at DESC"
                : "SELECT a.application_id, a.user_id, a.drive_id, a.status, u.full_name, u.department, u.cgpa, j.company, j.role_title, j.ctc_lpa " +
                  "FROM applications a JOIN users u ON a.user_id = u.user_id JOIN job_drives j ON a.drive_id = j.drive_id WHERE a.user_id = ? ORDER BY a.applied_at DESC";

        StringBuilder sb = new StringBuilder("[");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (!all) ps.setInt(1, user.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) sb.append(",");
                    first = false;
                    sb.append("{")
                      .append("\"applicationId\":").append(rs.getInt("application_id")).append(",")
                      .append("\"userId\":").append(rs.getInt("user_id")).append(",")
                      .append("\"driveId\":").append(rs.getInt("drive_id")).append(",")
                      .append("\"studentName\":\"").append(esc(rs.getString("full_name"))).append("\",")
                      .append("\"dept\":\"").append(esc(rs.getString("department"))).append("\",")
                      .append("\"cgpa\":").append(rs.getDouble("cgpa")).append(",")
                      .append("\"company\":\"").append(esc(rs.getString("company"))).append("\",")
                      .append("\"role\":\"").append(esc(rs.getString("role_title"))).append("\",")
                      .append("\"ctc\":\"").append(esc(rs.getString("ctc_lpa"))).append("\",")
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

        int driveId;
        try {
            driveId = Integer.parseInt(req.getParameter("driveId"));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Invalid driveId\"}");
            return;
        }

        String sql = "INSERT INTO applications (user_id, drive_id, status) VALUES (?, ?, 'APPLIED') " +
                     "ON DUPLICATE KEY UPDATE status = status";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, user.getUserId());
            ps.setInt(2, driveId);
            ps.executeUpdate();
            resp.getWriter().write("{\"ok\":true,\"status\":\"APPLIED\"}");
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

        int appId = Integer.parseInt(req.getParameter("applicationId"));
        String status = req.getParameter("status");
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE applications SET status = ? WHERE application_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, appId);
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
