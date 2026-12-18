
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

    // Add company, job and notification together
    public void addCompanyAndJob(
            String companyName,
            String location,
            String title,
            String desc,
            double ctc,
            double minCgpa,
            String branches,
            String deadline) throws SQLException {

        if (companyName == null || companyName.trim().isEmpty()
                || title == null || title.trim().isEmpty()
                || deadline == null || deadline.trim().isEmpty()) {
            throw new IllegalArgumentException("Required job details are missing.");
        }

        if (ctc <= 0 || minCgpa < 0 || minCgpa > 10) {
            throw new IllegalArgumentException("Invalid CTC or CGPA.");
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int companyId;

                String companySql =
                        "INSERT INTO companies (company_name, location) VALUES (?, ?)";

                try (PreparedStatement ps = con.prepareStatement(
                        companySql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, companyName.trim());
                    ps.setString(2, location);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Could not create company.");
                        }

                        companyId = keys.getInt(1);
                    }
                }

                String jobSql =
                        "INSERT INTO jobs (company_id, title, description, ctc_lpa, min_cgpa, eligible_branches, deadline) "
                                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(jobSql)) {

                    ps.setInt(1, companyId);
                    ps.setString(2, title.trim());
                    ps.setString(3, desc);
                    ps.setDouble(4, ctc);
                    ps.setDouble(5, minCgpa);
                    ps.setString(6, branches);
                    ps.setDate(7, java.sql.Date.valueOf(deadline));

                    ps.executeUpdate();
                }

                String notificationSql =
                        "INSERT INTO notifications (target_role, message) "
                                + "VALUES ('STUDENT', ?)";

                try (PreparedStatement ps = con.prepareStatement(notificationSql)) {

                    ps.setString(1,
                            "New Drive Posted: " + companyName
                                    + " hiring for " + title
                                    + " (" + ctc + " LPA)");

                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Search open jobs
    public List<Job> searchJobs(String keyword) {

        List<Job> list = new ArrayList<>();

        String sql =
                "SELECT j.*, c.company_name, c.location "
                        + "FROM jobs j "
                        + "JOIN companies c ON j.company_id = c.company_id "
                        + "WHERE j.status = 'OPEN' "
                        + "AND (c.company_name LIKE ? OR j.title LIKE ?) "
                        + "AND j.deadline >= CURRENT_DATE "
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

            System.err.println("Error searching jobs:");
            e.printStackTrace();
        }

        return list;
    }

    // Apply for a job
    public boolean applyForJob(int jobId, int studentId)
            throws SQLException {

        if (jobId <= 0 || studentId <= 0) {
            throw new IllegalArgumentException("Invalid job or student ID.");
        }

        String sql =
                "INSERT INTO applications (job_id, student_id) "
                        + "SELECT j.job_id, u.user_id "
                        + "FROM jobs j "
                        + "JOIN users u ON u.user_id = ? "
                        + "WHERE j.job_id = ? "
                        + "AND j.status = 'OPEN' "
                        + "AND j.deadline >= CURRENT_DATE "
                        + "AND u.role = 'STUDENT' "
                        + "AND u.is_placed = FALSE "
                        + "AND u.cgpa >= j.min_cgpa "
                        + "AND (j.eligible_branches IS NULL "
                        + "OR j.eligible_branches = '' "
                        + "OR FIND_IN_SET(u.department, REPLACE(j.eligible_branches, ' ', '')) > 0)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, jobId);

            int rows = ps.executeUpdate();

            System.out.println(
                    "Application insert result: " + rows
                            + ", Job ID: " + jobId
                            + ", Student ID: " + studentId
            );

            return rows > 0;

        } catch (SQLException e) {

            System.err.println("APPLICATION DATABASE ERROR");
            System.err.println("Job ID: " + jobId);
            System.err.println("Student ID: " + studentId);
            System.err.println("SQL Error: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());

            throw e;
        }
    }

    // Update application status
    public void updateApplicationStatus(
            int appId,
            String newStatus) throws SQLException {

        if (appId <= 0) {
            throw new IllegalArgumentException("Invalid application ID.");
        }

        if (newStatus == null ||
                !newStatus.matches(
                        "APPLIED|SHORTLISTED|INTERVIEW|SELECTED|REJECTED")) {

            throw new IllegalArgumentException("Invalid application status.");
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String sql =
                        "UPDATE applications SET status = ? WHERE app_id = ?";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, newStatus);
                    ps.setInt(2, appId);

                    int updated = ps.executeUpdate();

                    if (updated == 0) {
                        throw new SQLException("Application not found.");
                    }
                }

                if ("SELECTED".equals(newStatus)) {

                    String markPlaced =
                            "UPDATE users u "
                                    + "JOIN applications a ON u.user_id = a.student_id "
                                    + "SET u.is_placed = TRUE "
                                    + "WHERE a.app_id = ?";

                    try (PreparedStatement ps = con.prepareStatement(markPlaced)) {

                        ps.setInt(1, appId);
                        ps.executeUpdate();
                    }
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Retrieve all applications or filter by student
    public List<Map<String, Object>> getAllApplications(
            Integer studentIdFilter) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql =
                "SELECT a.app_id, a.status, a.applied_at, "
                        + "u.full_name, u.department, u.cgpa, u.resume_path, "
                        + "c.company_name, j.title, j.ctc_lpa "
                        + "FROM applications a "
                        + "JOIN users u ON a.student_id = u.user_id "
                        + "JOIN jobs j ON a.job_id = j.job_id "
                        + "JOIN companies c ON j.company_id = c.company_id "
                        + (studentIdFilter != null
                        ? "WHERE a.student_id = ? "
                        : "")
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
                    row.put("appliedAt", rs.getTimestamp("applied_at"));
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

            System.err.println("Error retrieving applications:");
            e.printStackTrace();
        }

        return list;
    }
}
