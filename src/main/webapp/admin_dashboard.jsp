<%@ page contentType="text/html;charset=UTF-8" import="java.util.*, com.placement.model.*" %>
<%
    User user = (User) session.getAttribute("loggedUser");
    boolean isAdmin = "ADMIN".equals(user.getRole());
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("deptStats");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <title><%= user.getRole() %> Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
</head>
<body class="bg-light">
<nav class="navbar navbar-dark bg-dark px-4">
    <span class="navbar-brand fw-bold">T&amp;P Cell (<%= user.getRole() %>) &mdash; <%= user.getFullName() %></span>
    <a href="<%= request.getContextPath() %>/auth?action=logout" class="btn btn-outline-light btn-sm">Logout</a>
</nav>

<div class="container py-4">
    <div class="row g-4 mb-4">
        <div class="col-md-6">
            <div class="card shadow-sm p-3 h-100">
                <h5 class="fw-bold">Department-Wise Placements</h5>
                <canvas id="placementChart"></canvas>
            </div>
        </div>

        <% if (isAdmin) { %>
        <div class="col-md-6">
            <div class="card shadow-sm p-3 h-100">
                <h5 class="fw-bold">Post New Company &amp; Job</h5>
                <form action="<%= request.getContextPath() %>/admin/job" method="post">
                    <input type="hidden" name="action" value="createJob">
                    <div class="row g-2 mb-2">
                        <div class="col"><input type="text" name="companyName" placeholder="Company Name" class="form-control" required></div>
                        <div class="col"><input type="text" name="location" placeholder="Location" class="form-control" required></div>
                    </div>
                    <div class="row g-2 mb-2">
                        <div class="col"><input type="text" name="title" placeholder="Job Role" class="form-control" required></div>
                        <div class="col"><input type="number" step="0.1" name="ctc" placeholder="CTC (LPA)" class="form-control" required></div>
                    </div>
                    <div class="row g-2 mb-2">
                        <div class="col"><input type="number" step="0.1" name="minCgpa" placeholder="Min CGPA (e.g. 7.5)" class="form-control" required></div>
                        <div class="col"><input type="text" name="branches" placeholder="Branches (CSE,IT,ECE)" class="form-control" required></div>
                        <div class="col"><input type="date" name="deadline" class="form-control" required></div>
                    </div>
                    <textarea name="description" placeholder="Job description &amp; selection rounds..." class="form-control mb-2" rows="2"></textarea>
                    <button class="btn btn-primary w-100">Publish Job Drive</button>
                </form>
            </div>
        </div>
        <% } %>
    </div>

    <div class="card shadow-sm p-3">
        <h5 class="fw-bold mb-3">Student Applications &amp; Selection Management</h5>
        <table class="table table-striped align-middle">
            <thead>
                <tr>
                    <th>Student</th><th>Branch / CGPA</th><th>Company &amp; Role</th><th>Resume</th><th>Status</th>
                    <% if (isAdmin) { %><th>Update Stage</th><% } %>
                </tr>
            </thead>
            <tbody>
            <%
                List> apps = (List>) request.getAttribute("applications");
                if (apps != null) {
                    for (Map<String, Object> a : apps) {
            %>
                <tr>
                    <td><%= a.get("studentName") %></td>
                    <td><%= a.get("department") %> (<%= a.get("cgpa") %>)</td>
                    <td><%= a.get("companyName") %> &mdash; <%= a.get("title") %></td>
                    <td>
                        <% if (a.get("resumePath") != null) { %>
                            <a href="<%= request.getContextPath() + "/" + a.get("resumePath") %>" target="_blank" class="btn btn-sm btn-outline-secondary">PDF</a>
                        <% } else { %>
                            <span class="text-muted">None</span>
                        <% } %>
                    </td>
                    <td><span class="badge bg-primary"><%= a.get("status") %></span></td>
                    <% if (isAdmin) { %>
                    <td>
                        <form action="<%= request.getContextPath() %>/admin/status" method="post" class="d-flex gap-1">
                            <input type="hidden" name="action" value="updateStatus">
                            <input type="hidden" name="appId" value="<%= a.get("appId") %>">
                            <select name="status" class="form-select form-select-sm">
                                <option value="SHORTLISTED">Shortlist</option>
                                <option value="INTERVIEW">Interview</option>
                                <option value="SELECTED">Select</option>
                                <option value="REJECTED">Reject</option>
                            </select>
                            <button class="btn btn-sm btn-success">Save</button>
                        </form>
                    </td>
                    <% } %>
                </tr>
            <%
                    }
                }
            %>
            </tbody>
        </table>
    </div>
</div>

<script>
const ctx = document.getElementById('placementChart');
new Chart(ctx, {
    type: 'bar',
    data: {
        labels: [<% if (stats != null) { for (String k : stats.keySet()) { %>"<%= k %>",<% } } %>],
        datasets: [{
            label: 'Students Placed',
            data: [<% if (stats != null) { for (Integer v : stats.values()) { %><%= v %>,<% } } %>],
            backgroundColor: '#0d6efd'
        }]
    },
    options: { responsive: true, scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } }
});
</script>
</body>
</html>
