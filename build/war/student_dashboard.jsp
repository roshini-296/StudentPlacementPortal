<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, com.placement.model.*" %>
<% User user = (User) session.getAttribute("loggedUser"); %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Student Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-primary px-4">
    <span class="navbar-brand fw-bold">Placement Portal &mdash; <%= user.getFullName() %> (<%= user.getDepartment() %> | CGPA: <%= user.getCgpa() %>)</span>
    <a href="<%= request.getContextPath() %>/auth?action=logout" class="btn btn-outline-light btn-sm">Logout</a>
</nav>

<div class="container py-4">
    <% if (request.getParameter("msg") != null) { %><div class="alert alert-success"><%= request.getParameter("msg") %></div><% } %>
    <% if (request.getParameter("error") != null) { %><div class="alert alert-danger"><%= request.getParameter("error") %></div><% } %>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="card shadow-sm p-3 mb-3">
                <h5 class="fw-bold">Profile &amp; Resume</h5>
                <form action="<%= request.getContextPath() %>/student/profile" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="action" value="updateProfile">
                    <div class="mb-2"><label>CGPA</label><input type="number" step="0.01" min="0" max="10" name="cgpa" value="<%= user.getCgpa() %>" class="form-control" required></div>
                    <div class="mb-2"><label>Skills</label><input type="text" name="skills" value="<%= user.getSkills() != null ? user.getSkills() : "" %>" class="form-control"></div>
                    <div class="mb-2"><label>Upload Resume (PDF)</label><input type="file" name="resume" accept=".pdf" class="form-control"></div>
                    <% if (user.getResumePath() != null) { %>
                        <small class="text-success d-block mb-2">Resume uploaded: <a href="<%= request.getContextPath() + "/" + user.getResumePath() %>" target="_blank">View PDF</a></small>
                    <% } %>
                    <button class="btn btn-primary btn-sm w-100">Save Profile</button>
                </form>
            </div>

            <% if (user.isPlaced()) { %>
            <div class="card shadow-sm p-3 border-success">
                <h5 class="fw-bold text-success">Share Your Success Story!</h5>
                <form action="<%= request.getContextPath() %>/student/story" method="post">
                    <input type="hidden" name="action" value="postStory">
                    <input type="text" name="companyName" placeholder="Company Name" class="form-control mb-2" required>
                    <input type="text" name="roleOffered" placeholder="Role Offered" class="form-control mb-2" required>
                    <input type="number" step="0.1" name="packageLpa" placeholder="Package (LPA)" class="form-control mb-2" required>
                    <textarea name="experienceText" placeholder="Interview rounds &amp; prep tips..." class="form-control mb-2" rows="3" required></textarea>
                    <button class="btn btn-success btn-sm w-100">Publish Experience</button>
                </form>
            </div>
            <% } %>
        </div>

        <div class="col-md-8">
            <div class="card shadow-sm p-3 mb-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="fw-bold mb-0">Active Placement Drives</h5>
                    <form class="d-flex" method="get" action="<%= request.getContextPath() %>/student/dashboard">
                        <input type="text" name="q" class="form-control form-control-sm me-2" placeholder="Search company/role...">
                        <button class="btn btn-sm btn-secondary">Search</button>
                    </form>
                </div>
                <table class="table table-hover align-middle">
                    <thead class="table-light">
                        <tr><th>Company</th><th>Role</th><th>CTC</th><th>Criteria</th><th>Eligibility</th><th>Action</th></tr>
                    </thead>
                    <tbody>
                    <%
                        List<Job> jobs = (List<Job>) request.getAttribute("jobs");
                        if (jobs != null) {
                            for (Job j : jobs) {
                                boolean eligible = (user.getCgpa() >= j.getMinCgpa())
                                        && j.getEligibleBranches() != null
                                        && j.getEligibleBranches().contains(user.getDepartment());
                    %>
                        <tr>
                            <td><strong><%= j.getCompanyName() %></strong><br><small class="text-muted"><%= j.getLocation() %></small></td>
                            <td><%= j.getTitle() %></td>
                            <td><%= j.getCtcLpa() %> LPA</td>
                            <td>CGPA &ge; <%= j.getMinCgpa() %><br><small><%= j.getEligibleBranches() %></small></td>
                            <td><span class="badge <%= eligible ? "bg-success" : "bg-danger" %>"><%= eligible ? "Eligible" : "Not Eligible" %></span></td>
                            <td>
                                <% if (eligible) { %>
                                <form action="<%= request.getContextPath() %>/student/apply" method="post">
                                    <input type="hidden" name="action" value="apply">
                                    <input type="hidden" name="jobId" value="<%= j.getJobId() %>">
                                    <input type="hidden" name="minCgpa" value="<%= j.getMinCgpa() %>">
                                    <input type="hidden" name="branches" value="<%= j.getEligibleBranches() %>">
                                    <button class="btn btn-sm btn-primary">Apply</button>
                                </form>
                                <% } else { %>
                                <button class="btn btn-sm btn-secondary" disabled>Locked</button>
                                <% } %>
                            </td>
                        </tr>
                    <%
                            }
                        }
                    %>
                    </tbody>
                </table>
            </div>

            <div class="card shadow-sm p-3">
                <h5 class="fw-bold mb-3">My Applications</h5>
                <table class="table table-bordered">
                    <thead><tr><th>Company</th><th>Role</th><th>CTC</th><th>Status</th></tr></thead>
                    <tbody>
                    <%
                        List> apps = (List>) request.getAttribute("applications");
                        if (apps != null) {
                            for (Map<String, Object> a : apps) {
                    %>
                        <tr>
                            <td><%= a.get("companyName") %></td>
                            <td><%= a.get("title") %></td>
                            <td><%= a.get("ctc") %> LPA</td>
                            <td><span class="badge bg-info text-dark"><%= a.get("status") %></span></td>
                        </tr>
                    <%
                            }
                        }
                    %>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
</body>
</html>
