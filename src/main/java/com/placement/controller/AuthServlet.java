package com.placement.controller;

import com.placement.dao.UserDAO;
import com.placement.model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("register".equals(action)) {
            User u = new User();
            u.setFullName(req.getParameter("fullName"));
            u.setEmail(req.getParameter("email"));
            u.setPasswordHash(req.getParameter("password"));
            u.setDepartment(req.getParameter("department"));
            u.setCgpa(Double.parseDouble(req.getParameter("cgpa")));
            u.setSkills(req.getParameter("skills"));

            String result = userDAO.registerStudent(u);
            if ("OK".equals(result)) {
                resp.sendRedirect("login.jsp?msg=Registration+successful.+Please+login.");
            } else if ("DUPLICATE".equals(result)) {
                resp.sendRedirect("register.jsp?error=Email+already+exists.");
            } else {
                resp.sendRedirect("register.jsp?error=Database+error+during+registration.+Check+Tomcat+logs.");
            }
        } else if ("login".equals(action)) {
            User user = userDAO.authenticate(req.getParameter("email"), req.getParameter("password"));
            if (user != null) {
                HttpSession session = req.getSession(true);
                session.setAttribute("loggedUser", user);
                session.setMaxInactiveInterval(30 * 60);

                switch (user.getRole()) {
                    case "ADMIN":
                        resp.sendRedirect("admin/dashboard");
                        break;
                    case "FACULTY":
                        resp.sendRedirect("faculty/dashboard");
                        break;
                    default:
                        resp.sendRedirect("student/dashboard");
                        break;
                }
            } else {
                resp.sendRedirect("login.jsp?error=Invalid+credentials");
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("logout".equals(req.getParameter("action"))) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect("login.jsp?msg=Logged+out+successfully");
        }
    }
}
