package com.placement.controller;

import com.placement.dao.JobDAO;
import com.placement.dao.UserDAO;
import com.placement.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/admin/*", "/faculty/*"})
public class AdminServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final JobDAO jobDAO = new JobDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("students", userDAO.getAllStudents());
        req.setAttribute("jobs", jobDAO.searchJobs(""));
        req.setAttribute("applications", jobDAO.getAllApplications(null));
        req.setAttribute("deptStats", userDAO.getDepartmentPlacementStats());

        String uri = req.getRequestURI();
        if (uri.contains("/faculty")) {
            req.getRequestDispatcher("/faculty_dashboard.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/admin_dashboard.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        try {
            if ("createJob".equals(action)) {
                jobDAO.addCompanyAndJob(
                        req.getParameter("companyName"),
                        req.getParameter("location"),
                        req.getParameter("title"),
                        req.getParameter("description"),
                        Double.parseDouble(req.getParameter("ctc")),
                        Double.parseDouble(req.getParameter("minCgpa")),
                        req.getParameter("branches"),
                        req.getParameter("deadline")
                );
            } else if ("updateStatus".equals(action)) {
                jobDAO.updateApplicationStatus(
                        Integer.parseInt(req.getParameter("appId")),
                        req.getParameter("status")
                );
            } else if ("broadcast".equals(action)) {
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(
                             "INSERT INTO notifications (target_role, message) VALUES (?, ?)")) {
                    ps.setString(1, req.getParameter("targetRole"));
                    ps.setString(2, req.getParameter("message"));
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        resp.sendRedirect(req.getContextPath() + "/admin/dashboard?msg=Action+completed");
    }
}
