package com.placement.controller;

import com.placement.dao.UserDAO;
import com.placement.model.User;
import java.io.IOException;
import java.io.PrintWriter;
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
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String action = req.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            action = "login";
        }

        if ("register".equalsIgnoreCase(action.trim())) {
            handleRegister(req, resp);
        } else {
            handleLogin(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJson(resp, "{\"ok\":false,\"error\":\"Email and password are required.\"}");
            return;
        }

        try {
            User user = userDAO.authenticate(email.trim(), password);

            if (user == null) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                writeJson(resp, "{\"ok\":false,\"error\":\"Invalid email or password.\"}");
                return;
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("loggedUser", user);

            String json = String.format(
                "{\"ok\":true,\"userId\":%d,\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"%s\",\"department\":\"%s\",\"cgpa\":%.2f,\"placed\":%s}",
                user.getUserId(),
                escapeJson(user.getFullName()),
                escapeJson(user.getEmail()),
                escapeJson(user.getRole()),
                escapeJson(user.getDepartment()),
                user.getCgpa(),
                user.isPlaced()
            );

            resp.setStatus(HttpServletResponse.SC_OK);
            writeJson(resp, json);
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeJson(resp, "{\"ok\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String department = req.getParameter("department");
        String cgpaStr = req.getParameter("cgpa");

        if (fullName == null || fullName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJson(resp, "{\"ok\":false,\"error\":\"Name, email, and password are required.\"}");
            return;
        }

        double cgpa = 0.0;
        try {
            if (cgpaStr != null && !cgpaStr.trim().isEmpty()) {
                cgpa = Double.parseDouble(cgpaStr.trim());
            }
        } catch (NumberFormatException ignored) {
            cgpa = 0.0;
        }

        try {
            User newUser = new User();
            newUser.setFullName(fullName.trim());
            newUser.setEmail(email.trim());
            newUser.setPassword(password);
            newUser.setRole("STUDENT");
            newUser.setDepartment(department != null && !department.trim().isEmpty() ? department.trim() : "CSE");
            newUser.setCgpa(cgpa);

            String regResult = userDAO.registerStudent(newUser);
            if (regResult != null && !regResult.trim().isEmpty()
                    && !"OK".equalsIgnoreCase(regResult.trim())
                    && !"SUCCESS".equalsIgnoreCase(regResult.trim())) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT);
                writeJson(resp, "{\"ok\":false,\"error\":\"" + escapeJson(regResult) + "\"}");
                return;
            }

            User createdUser = userDAO.authenticate(email.trim(), password);
            if (createdUser != null) {
                HttpSession session = req.getSession(true);
                session.setAttribute("loggedUser", createdUser);
            }

            String json = String.format(
                "{\"ok\":true,\"userId\":%d,\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"STUDENT\",\"department\":\"%s\",\"cgpa\":%.2f,\"placed\":false}",
                createdUser != null ? createdUser.getUserId() : 0,
                escapeJson(fullName.trim()),
                escapeJson(email.trim()),
                escapeJson(newUser.getDepartment()),
                cgpa
            );

            resp.setStatus(HttpServletResponse.SC_OK);
            writeJson(resp, json);
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeJson(resp, "{\"ok\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void writeJson(HttpServletResponse resp, String json) throws IOException {
        PrintWriter out = resp.getWriter();
        out.print(json);
        out.flush();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
