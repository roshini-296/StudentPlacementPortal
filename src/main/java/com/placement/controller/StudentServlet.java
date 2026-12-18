package com.placement.controller;

import com.placement.dao.JobDAO;
import com.placement.dao.UserDAO;
import com.placement.model.User;
import com.placement.util.DBConnection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@WebServlet("/student/*")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 5 * 1024 * 1024)
public class StudentServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();
    private final JobDAO jobDAO = new JobDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("loggedUser");
        String query = req.getParameter("q");

        req.setAttribute("jobs", jobDAO.searchJobs(query));
        req.setAttribute("applications", jobDAO.getAllApplications(user.getUserId()));
        req.getRequestDispatcher("/student_dashboard.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("loggedUser");
        String action = req.getParameter("action");

        if ("updateProfile".equals(action)) {
            double cgpa = Double.parseDouble(req.getParameter("cgpa"));
            String skills = req.getParameter("skills");
            Part filePart = req.getPart("resume");
            String dbPath = null;

            if (filePart != null && filePart.getSize() > 0) {
                String fileName = "resume_" + user.getUserId() + "_" + System.currentTimeMillis() + ".pdf";
                String uploadDir = getServletContext().getRealPath("")
                        + File.separator + "uploads" + File.separator + "resumes";
                Files.createDirectories(Paths.get(uploadDir));
                filePart.write(uploadDir + File.separator + fileName);
                dbPath = "uploads/resumes/" + fileName;
                user.setResumePath(dbPath);
            }

            userDAO.updateProfileAndResume(user.getUserId(), cgpa, skills, dbPath);
            user.setCgpa(cgpa);
            user.setSkills(skills);
            resp.sendRedirect(req.getContextPath() + "/student/dashboard?msg=Profile+updated");

        }
} else if ("apply".equals(action)) {
    int jobId = Integer.parseInt(req.getParameter("jobId"));
    double minCgpa = Double.parseDouble(req.getParameter("minCgpa"));
    String branches = req.getParameter("branches");

    if (user.getCgpa() < minCgpa
            || branches == null
            || !branches.contains(user.getDepartment())) {

        resp.sendRedirect(req.getContextPath()
                + "/student/dashboard?error=Eligibility+criteria+not+met");
        return;
    }

    if (user.getResumePath() == null
            || user.getResumePath().trim().isEmpty()) {

        resp.sendRedirect(req.getContextPath()
                + "/student/dashboard?error=Upload+your+resume+before+applying");
        return;
    }

    try {
        boolean applied = jobDAO.applyForJob(jobId, user.getUserId());

        if (applied) {
            resp.sendRedirect(req.getContextPath()
                    + "/student/dashboard?msg=Application+submitted");
        } else {
            resp.sendRedirect(req.getContextPath()
                    + "/student/dashboard?error=Application+not+submitted.+Check+eligibility+or+whether+you+already+applied");
        }

    } catch (SQLException e) {
        System.err.println("Failed to submit job application.");
        e.printStackTrace();

        resp.sendRedirect(req.getContextPath()
                + "/student/dashboard?error=Database+error.+Please+try+again+later");
    }

} else if ("postStory".equals(action) && user.isPlaced()) {
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
                 "INSERT INTO success_stories (student_id, company_name, role_offered, package_lpa, experience_text) VALUES (?, ?, ?, ?, ?)")) {

        ps.setInt(1, user.getUserId());
        ps.setString(2, req.getParameter("companyName"));
        ps.setString(3, req.getParameter("roleOffered"));
        ps.setDouble(4, Double.parseDouble(req.getParameter("packageLpa")));
        ps.setString(5, req.getParameter("experienceText"));

        ps.executeUpdate();

    } catch (SQLException e) {
        System.err.println("Failed to submit success story.");
        e.printStackTrace();

        resp.sendRedirect(req.getContextPath()
                + "/student/dashboard?error=Could+not+submit+success+story");
        return;
    }

    resp.sendRedirect(req.getContextPath()
            + "/student/dashboard?msg=Success+story+submitted+for+approval");
}
