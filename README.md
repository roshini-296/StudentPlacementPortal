# Student Placement Portal

A campus placement management web application built with Java Servlets, JSP, JDBC, MySQL, Bootstrap 5, and Chart.js following an MVC layout, deployed on Apache Tomcat 9.

## Features

- **Authentication & Access Control**: Database-backed student registration and role-based login (`STUDENT`, `FACULTY`, `ADMIN`) using SHA-256 password hashing, HTTP session handling, and a servlet filter (`AuthFilter`) guarding role routes.
- **Student Workflow**: Profile and CGPA/skill updates, PDF resume upload (`@MultipartConfig`), job search, branch and CGPA eligibility checks, job applications, application status tracking, and success story submission for placed students.
- **Admin & Faculty Workflow**: Company and job drive creation with automatic student notifications, application stage updates (`SHORTLISTED`, `INTERVIEW`, `SELECTED`, `REJECTED`), placement flag updates on selection, and a Chart.js bar chart of department-wise placements. Faculty views read placement data while keeping write actions restricted to admins.

## Tech Stack

- **Frontend**: HTML5, CSS3, JavaScript, Bootstrap 5, Chart.js
- **Backend**: Java, Java Servlets, JSP, JDBC
- **Database**: MySQL
- **Server**: Apache Tomcat 9

## Project Structure

```text
StudentPlacementPortal/
├── schema.sql
└── src/
    └── main/
        ├── java/com/placement/
        │   ├── controller/
        │   │   ├── AdminServlet.java
        │   │   ├── AuthServlet.java
        │   │   └── StudentServlet.java
        │   ├── dao/
        │   │   ├── JobDAO.java
        │   │   └── UserDAO.java
        │   ├── filter/
        │   │   └── AuthFilter.java
        │   ├── model/
        │   │   ├── Job.java
        │   │   └── User.java
        │   └── util/
        │       ├── DBConnection.java
        │       └── PasswordUtil.java
        └── webapp/
            ├── WEB-INF/
            │   ├── lib/
            │   └── web.xml
            ├── uploads/resumes/
            ├── admin_dashboard.jsp
            ├── faculty_dashboard.jsp
            ├── login.jsp
            ├── register.jsp
            └── student_dashboard.jsp
