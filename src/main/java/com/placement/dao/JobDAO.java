package com.placement.dao;

import com.placement.model.Job;
import com.placement.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JobDAO {
    public void addCompanyAndJob(String companyName, String location, String title, String desc,
                               double ctc, double minCgpa, String branches, String deadline) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int companyId = 0;
                try (PreparedStatement psComp = con.prepareStatement(
                        "INSERT INTO companies (company_name, location) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    psComp.setString(1, companyName);
                    psComp.setString(2, location);
                    psComp.executeUpdate();
                    try (ResultSet keys = psComp.getGeneratedKeys()) {
                        if (keys.next()) {
                            companyId = keys.getInt(1);
                        }
                    }
                }
                try (PreparedStatement psJob = con.prepareStatement(
                        "INSERT INTO jobs (company_id, title, description, ctc_lpa, min_cgpa, eligible_branches, deadline) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    psJob.setInt(1, companyId);
                    psJob.setString(2, title);
                    psJob.setString(3, desc);
                    psJob.setDouble(4, ctc);
                    psJob.setDouble(5, minCgpa);
                    psJob.setString(6, branches);
                    psJob.setDate(7, java.sql.Date.valueOf(deadline));
                    psJob.executeUpdate();
                }
                try (PreparedStatement psNotif = con.prepareStatement(
                        "INSERT INTO notifications (target_role, message) VALUES ('STUDENT', ?)")) {
                    psNotif.setString(1, "New Drive Posted: " + companyName + " hiring for " + title + " (" + ctc + " LPA)");
                    psNotif.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Job> searchJobs(String keyword) {
        List<Job> list = new ArrayList<>();
        String sql = "SELECT j.*, c.company_name, c.location FROM jobs j "
                + "JOIN companies c ON j.company_id = c.company_id "
                + "WHERE j.status='OPEN' AND (c.company_name LIKE ? OR j.title LIKE ?) "
                + "ORDER BY j.deadline ASC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String q = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, q);
            ps.setString(2, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Job j = new Job();
                    j.setJobId(rs.getInt("job_id"));
                    j.setCompanyId(rs.getInt("company_id"));
                    j.setCompanyName(rs.getString("company_name"));
                    j.setLocation(rs.getString("location"));
                    j.setTitle(rs.getString("title"));
                    j.setDescription(rs.getString("description"));
                    j.setCtcLpa(rs.getDouble("ctc_lpa"));
                    j.setMinCgpa(rs.getDouble("min_cgpa"));
                    j.setEligibleBranches(rs.getString("eligible_branches"));
                    j.setDeadline(rs.getDate("deadline"));
                    j.setStatus(rs.getString("status"));
                    list.add(j);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean applyForJob(int jobId, int studentId) {
        String sql = "INSERT INTO applications (job_id, student_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public void updateApplicationStatus(int appId, String newStatus) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement("UPDATE applications SET status=? WHERE app_id=?")) {
                    ps.setString(1, newStatus);
                    ps.setInt(2, appId);
                    ps.executeUpdate();
                }
                if ("SELECTED".equals(newStatus)) {
                    String markPlaced = "UPDATE users u JOIN applications a ON u.user_id = a.student_id "
                            + "SET u.is_placed = TRUE WHERE a.app_id = ?";
                    try (PreparedStatement ps2 = con.prepareStatement(markPlaced)) {
                        ps2.setInt(1, appId);
                        ps2.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List> getAllApplications(Integer studentIdFilter) {
        List> list = new ArrayList<>();
        String sql = "SELECT a.app_id, a.status, a.applied_at, u.full_name, u.department, u.cgpa, u.resume_path, "
                + "c.company_name, j.title, j.ctc_lpa "
                + "FROM applications a JOIN users u ON a.student_id = u.user_id "
                + "JOIN jobs j ON a.job_id = j.job_id JOIN companies c ON j.company_id = c.company_id "
                + (studentIdFilter != null ? "WHERE a.student_id = ? " : "")
                + "ORDER BY a.applied_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (studentIdFilter != null) {
                ps.setInt(1, studentIdFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("appId", rs.getInt("app_id"));
                    row.put("status", rs.getString("status"));
                    row.put("studentName", rs.getString("full_name"));
                    row.put("department", rs.getString("department"));
                    row.put("cgpa", rs.getDouble("cgpa"));
                    row.put("resumePath", rs.getString("resume_path"));
                    row.put("companyName", rs.getString("company_name"));
                    row.put("title", rs.getString("title"));
                    row.put("ctc", rs.getDouble("ctc_lpa"));
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
