<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Placement Portal | Login</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center vh-100">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-4">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4">
                    <h4 class="text-center mb-3 fw-bold text-primary">Campus Placement Portal</h4>
                    <% if (request.getParameter("error") != null) { %>
                        <div class="alert alert-danger py-2"><%= request.getParameter("error") %></div>
                    <% } %>
                    <% if (request.getParameter("msg") != null) { %>
                        <div class="alert alert-success py-2"><%= request.getParameter("msg") %></div>
                    <% } %>
                    <form action="auth" method="post">
                        <input type="hidden" name="action" value="login">
                        <div class="mb-3">
                            <label class="form-label">College Email</label>
                            <input type="email" name="email" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Password</label>
                            <input type="password" name="password" class="form-control" required>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">Sign In</button>
                    </form>
                    <div class="text-center mt-3">
                        <a href="register.jsp" class="text-decoration-none">New Student? Register Here</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
