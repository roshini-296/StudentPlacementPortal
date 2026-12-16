<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Placement Portal | Home</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex flex-column min-vh-100">
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand fw-bold" href="index.jsp">Student Placement Portal</a>
        <div class="d-flex gap-2">
            <a href="login.jsp" class="btn btn-outline-light btn-sm">Login</a>
            <a href="register.jsp" class="btn btn-primary btn-sm">Student Register</a>
        </div>
    </div>
</nav>

<header class="bg-primary text-white py-5">
    <div class="container py-3">
        <div class="row align-items-center g-4">
            <div class="col-lg-7">
                <h1 class="display-5 fw-bold mb-3">Campus Placement &amp; Career Portal</h1>
                <p class="lead mb-4">
                    Discover eligible job drives, upload resumes, track application stages, and monitor
                    department-wise placement outcomes across students, faculty, and the placement cell.
                </p>
                <div class="d-flex flex-wrap gap-2">
                    <a href="login.jsp" class="btn btn-light btn-lg text-primary fw-semibold">Login to Portal</a>
                    <a href="register.jsp" class="btn btn-outline-light btn-lg">Register as Student</a>
                </div>
            </div>
            <div class="col-lg-5">
                <div class="card text-dark shadow-sm border-0">
                    <div class="card-body p-4">
                        <h5 class="fw-bold mb-3">Role Portals</h5>
                        <ul class="list-unstyled mb-0">
                            <li class="mb-2"><strong>Students:</strong> Check eligibility, apply to drives, upload PDF resumes, and track status.</li>
                            <li class="mb-2"><strong>Faculty:</strong> Monitor student eligibility, applications, and placement statistics.</li>
                            <li><strong>Placement Admin:</strong> Manage companies, job postings, shortlisting, selection, and stories.</li>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </div>
</header>

<main class="container my-5 flex-grow-1">
    <div class="row g-4">
        <div class="col-md-4">
            <div class="card h-100 shadow-sm border-0">
                <div class="card-body">
                    <h5 class="fw-bold text-primary">Eligibility &amp; Job Drives</h5>
                    <p class="text-muted mb-0">Filter open roles by branch and CGPA cutoff with clear eligibility checks before applying.</p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card h-100 shadow-sm border-0">
                <div class="card-body">
                    <h5 class="fw-bold text-primary">Application Tracking</h5>
                    <p class="text-muted mb-0">Follow applications from applied and shortlisted stages through interviews and final selection.</p>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card h-100 shadow-sm border-0">
                <div class="card-body">
                    <h5 class="fw-bold text-primary">Placement Analytics</h5>
                    <p class="text-muted mb-0">Visualize department-wise placement progress and learn from selected student experiences.</p>
                </div>
            </div>
        </div>
    </div>
</main>

<footer class="bg-dark text-light py-3 mt-auto">
    <div class="container d-flex justify-content-between align-items-center small">
        <span>Student Placement Portal</span>
        <div class="d-flex gap-3">
            <a href="login.jsp" class="text-light text-decoration-none">Login</a>
            <a href="register.jsp" class="text-light text-decoration-none">Register</a>
        </div>
    </div>
</footer>
</body>
</html>
