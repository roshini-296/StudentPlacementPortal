<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Student Registration</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light py-5">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-sm border-0 p-4">
                <h4 class="fw-bold text-primary mb-3">Student Registration</h4>
                <% if (request.getParameter("error") != null) { %>
                    <div class="alert alert-danger py-2"><%= request.getParameter("error") %></div>
                <% } %>
                <form action="auth" method="post">
                    <input type="hidden" name="action" value="register">
                    <div class="mb-2"><label>Full Name</label><input type="text" name="fullName" class="form-control" required></div>
                    <div class="mb-2"><label>Email</label><input type="email" name="email" class="form-control" required></div>
                    <div class="mb-2"><label>Password</label><input type="password" name="password" class="form-control" required></div>
                    <div class="row mb-2">
                        <div class="col"><label>Branch</label>
                            <select name="department" class="form-select">
                                <option value="CSE">CSE</option>
                                <option value="IT">IT</option>
                                <option value="ECE">ECE</option>
                                <option value="EEE">EEE</option>
                            </select>
                        </div>
                        <div class="col"><label>Current CGPA</label><input type="number" step="0.01" min="0" max="10" name="cgpa" class="form-control" required></div>
                    </div>
                    <div class="mb-3"><label>Key Skills</label><input type="text" name="skills" placeholder="Java, SQL, React" class="form-control"></div>
                    <button type="submit" class="btn btn-success w-100">Create Account</button>
                </form>
                <div class="text-center mt-3">
                    <a href="login.jsp" class="text-decoration-none">Already registered? Login</a>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
