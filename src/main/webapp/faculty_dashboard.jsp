<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.placement.model.User" %>
<%
    User u = (User) session.getAttribute("user");
    if (u == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    String role = u.getRole() == null ? "" : u.getRole().trim().toUpperCase();
    if ("ADMIN".equals(role)) {
        response.sendRedirect(request.getContextPath() + "/admin_dashboard.jsp");
        return;
    }
    if (!"FACULTY".equals(role)) {
        response.sendRedirect(request.getContextPath() + "/student_dashboard.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <title>Faculty Coordinator Dashboard</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
</head>
<body class="bg-light">
  <nav class="navbar navbar-dark bg-success px-4">
    <span class="navbar-brand fw-bold">Faculty Dashboard — Department Mentor</span>
    <span class="text-white small"><%= u.getFullName() %> (FACULTY)</span>
  </nav>
  <div class="container py-4">
    <div class="alert alert-success">Signed in as <strong><%= u.getEmail() %></strong> — Role: <strong>FACULTY</strong> (<%= u.getDepartment() %>)</div>
    <div class="row g-3">
      <div class="col-md-4"><div class="card p-3"><h6>CGPA &amp; Eligibility</h6><p class="small text-secondary mb-0">Track department students meeting drive cutoffs.</p></div></div>
      <div class="col-md-4"><div class="card p-3"><h6>Mock Labs &amp; Prep</h6><p class="small text-secondary mb-0">Monitor coding, aptitude, and resume readiness.</p></div></div>
      <div class="col-md-4"><div class="card p-3"><h6>Drive Oversight</h6><p class="small text-secondary mb-0">Read-only view of active campus drives.</p></div></div>
    </div>
  </div>
</body>
</html>
