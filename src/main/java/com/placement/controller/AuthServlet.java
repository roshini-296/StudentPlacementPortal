package com.placement.controller;

import com.placement.dao.UserDAO;
import com.placement.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.regex.Pattern;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final String FACULTY_ACCESS_CODE = "FACULTY2026";
    private static final String ADMIN_ACCESS_CODE = "ADMIN2026";

    private final UserDAO userDAO = new UserDAO();
    @Override
protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    resp.setContentType("application/json;charset=UTF-8");
    HttpSession session = req.getSession(false);
    User user = (session != null) ? (User) session.getAttribute("user") : null;
    if (user == null) {
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.getWriter().write("{\"ok\":false}");
        return;
    }
    resp.getWriter().write(
        "{\"ok\":true," +
        "\"userId\":" + user.getUserId() + "," +
        "\"fullName\":\"" + user.getFullName().replace("\"", "\\\"") + "\"," +
        "\"email\":\"" + user.getEmail().replace("\"", "\\\"") + "\"," +
        "\"role\":\"" + user.getRole() + "\"," +
        "\"department\":\"" + user.getDepartment() + "\"," +
        "\"cgpa\":" + user.getCgpa() + "," +
        "\"placed\":" + user.isPlaced() +
        "}"
    );
}

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json; charset=UTF-8");

        String action = trimOrEmpty(req.getParameter("action")).toLowerCase();
        if ("register".equals(action)) {
            handleRegister(req, resp);
        } else if ("logout".equals(action)) {
            HttpSession session = req.getSession(false);
            if (session != null) session.invalidate();
            writeJson(resp, HttpServletResponse.SC_OK, "{\"ok\":true,\"message\":\"Logged out\"}");
        } else {
            handleLogin(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String email = trimOrEmpty(req.getParameter("email"));
        String password = req.getParameter("password");

        if (!EMAIL_REGEX.matcher(email).matches() || password == null || password.isEmpty()) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"ok\":false,\"error\":\"Please enter a valid email and password.\"}");
            return;
        }

        User user = userDAO.authenticate(email, password);
        if (user == null) {
            writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                    "{\"ok\":false,\"error\":\"Invalid email or password.\"}");
            return;
        }

        String role = UserDAO.normalizeRole(user.getRole());
        HttpSession session = req.getSession(true);
        session.setAttribute("user", user);
        session.setAttribute("role", role);

        String json = String.format(
                "{\"ok\":true,\"userId\":%d,\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"%s\",\"department\":\"%s\",\"cgpa\":%.2f,\"placed\":%s}",
                user.getUserId(),
                escapeJson(user.getFullName()),
                escapeJson(user.getEmail()),
                escapeJson(role),
                escapeJson(user.getDepartment()),
                user.getCgpa(),
                user.isPlaced()
        );
        writeJson(resp, HttpServletResponse.SC_OK, json);
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String fullName = trimOrEmpty(req.getParameter("fullName"));
        String email = trimOrEmpty(req.getParameter("email"));
        String password = req.getParameter("password");
        String role = UserDAO.normalizeRole(req.getParameter("role"));
        String staffCode = trimOrEmpty(req.getParameter("staffCode"));
        String department = trimOrEmpty(req.getParameter("department"));
        String skills = trimOrEmpty(req.getParameter("skills"));
        String cgpaRaw = trimOrEmpty(req.getParameter("cgpa"));

        if (fullName.isEmpty() || !EMAIL_REGEX.matcher(email).matches() || password == null || password.length() < 6) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"ok\":false,\"error\":\"Provide full name, valid email, and password (min 6 chars).\"}");
            return;
        }

        if ("FACULTY".equals(role) && !FACULTY_ACCESS_CODE.equals(staffCode)) {
            writeJson(resp, HttpServletResponse.SC_FORBIDDEN,
                    "{\"ok\":false,\"error\":\"Invalid Faculty access code. Use FACULTY2026\"}");
            return;
        }

        if ("ADMIN".equals(role) && !ADMIN_ACCESS_CODE.equals(staffCode)) {
            writeJson(resp, HttpServletResponse.SC_FORBIDDEN,
                    "{\"ok\":false,\"error\":\"Invalid Admin access code. Use ADMIN2026\"}");
            return;
        }

        double cgpa = 0.0;
        if ("STUDENT".equals(role)) {
            try {
                cgpa = Double.parseDouble(cgpaRaw);
            } catch (NumberFormatException e) {
                cgpa = 0.0;
            }
        }

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPasswordHash(password);
        newUser.setRole(role);
        newUser.setDepartment(department.isEmpty() ? ("STUDENT".equals(role) ? "CSE" : "T&P Cell") : department);
        newUser.setCgpa(cgpa);
        newUser.setSkills(skills);
        newUser.setPlaced(false);

        String result = userDAO.registerUser(newUser);
        if ("DUPLICATE".equals(result)) {
            writeJson(resp, HttpServletResponse.SC_CONFLICT,
                    "{\"ok\":false,\"error\":\"An account with this email already exists.\"}");
            return;
        }
        if (!"OK".equals(result)) {
            writeJson(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"ok\":false,\"error\":\"Database error while creating account.\"}");
            return;
        }

        writeJson(resp, HttpServletResponse.SC_CREATED,
                String.format("{\"ok\":true,\"role\":\"%s\",\"message\":\"%s account created successfully.\"}",
                        escapeJson(role), escapeJson(role)));
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private void writeJson(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        try (PrintWriter out = resp.getWriter()) {
            out.print(json);
            out.flush();
        }
    }
}
