<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.placement.model.User" %>
<%
    User u = (User) session.getAttribute("user");
    if (u == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    String role = u.getRole() == null ? "" : u.getRole().trim().toUpperCase();
    if ("FACULTY".equals(role)) {
        response.sendRedirect(request.getContextPath() + "/faculty_dashboard.jsp");
        return;
    }
    if (!"ADMIN".equals(role)) {
        response.sendRedirect(request.getContextPath() + "/student_dashboard.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <title>Placement Admin Dashboard</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
</head>
<body class="bg-light">
  <nav class="navbar navbar-dark bg-dark px-4">
    <span class="navbar-brand fw-bold">Admin Dashboard — Placement Cell</span>
    <span class="text-warning small"><%= u.getFullName() %> (ADMIN)</span>
  </nav>
  <div class="container py-4">
    <div class="alert alert-warning">Signed in as <strong><%= u.getEmail() %></strong> — Role: <strong>ADMIN</strong></div>
    <div class="row g-3">
      <div class="col-md-4"><div class="card p-3"><h6>Post Company Drives</h6><p class="small text-secondary mb-0">Manage recruiter drives, CTC, and eligibility criteria.</p></div></div>
      <div class="col-md-4"><div class="card p-3"><h6>Candidate Selection</h6><p class="small text-secondary mb-0">Update APPLIED, SHORTLISTED, SELECTED, REJECTED.</p></div></div>
      <div class="col-md-4"><div class="card p-3"><h6>Approve Stories</h6><p class="small text-secondary mb-0">Publish alumni placement stories to the portal.</p></div></div>
    </div>
  </div>
</body>
</html>
