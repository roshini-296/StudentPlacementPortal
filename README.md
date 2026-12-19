```markdown
# 🎓 Student Placement Portal — Training & Placement Cell

<p align="center">
  🚀 A full-stack campus placement management platform built with <strong>Java Servlets, JSP, JDBC, MySQL &amp; Apache Tomcat 9</strong>, along with a zero-backend <strong>GitHub Pages (localStorage)</strong> interactive frontend so every dashboard works seamlessly both locally and online.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img src="https://img.shields.io/badge/JSP%20%26%20Servlets-007396?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Apache%20Tomcat-9.0.58-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black" />
  <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" />
  <img src="https://img.shields.io/badge/Bootstrap-5.3.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white" />
  <img src="https://img.shields.io/badge/Chart.js-4.4.4-FF6384?style=for-the-badge&logo=chartdotjs&logoColor=white" />
  <img src="https://img.shields.io/badge/GitHub%20Pages-localStorage-222222?style=for-the-badge&logo=githubpages&logoColor=white" />
</p>

<br>

---

## 🔗 Live Demo & Repository

- **GitHub Pages (Frontend / `localStorage` Mode):** [https://roshini-296.github.io/StudentPlacementPortal/](https://roshini-296.github.io/StudentPlacementPortal/)
- **Local Tomcat 9 Deployment:** `http://localhost:8080/StudentPlacementPortal/`
- **GitHub Repository:** [https://github.com/roshini-296/StudentPlacementPortal](https://github.com/roshini-296/StudentPlacementPortal)

<br>

---

## 📖 Problem Statement

The conventional campus placement workflow suffers from significant inefficiencies due to fragmented, manual coordination:

### Communication Bottlenecks
- **Email & Chat Overload:** Placement updates about eligibility, drives, and results get scattered across emails, WhatsApp groups, and physical notice boards.
- **Information Delays:** Critical updates about open drives and selection status take time to reach students and faculty coordinators.

### Administrative Overhead
- **Data Duplication:** Students repeatedly enter the same details (CGPA, branch, resume) for multiple company drives.
- **Duplicate Applications:** Without strict tracking, students can accidentally re-apply or lose track of which drives they already applied to.
- **Unmoderated Content:** Alumni/senior success stories require an approval workflow before being displayed publicly on the portal home page.

### Deployment & Hosting Gap
- **Static vs. Dynamic Hosting:** GitHub Pages serves static HTML/CSS/JS files only and cannot execute Java Servlets or connect to MySQL (`placement_db`). Without a client-side fallback, backend form submissions fail on public GitHub Pages links.

<br>

---

## 💡 Our Solution

**Student Placement Portal** solves these issues with a unified, role-based web application featuring **dedicated dashboards for Students, Faculty Coordinators, and Placement Admins**, complete with live analytics and a **dual-mode persistence layer** (`localStorage` on GitHub Pages, `MySQL` on Apache Tomcat 9).

### 👨‍🎓 For Students
- **Role-Based Registration & Login:** Create an account with full name, email, department, CGPA, and skills.
- **Automatic Eligibility Screening:** Every open drive is automatically checked against the student's **CGPA** and **branch** criteria (`Eligible` / `Not Eligible`).
- **One-Click Apply & Duplicate Protection:** Applying to a drive immediately adds it to the **My Applications** card, increments the KPI counter, updates the readiness chart, and locks the button as **`Applied`** (disabled) so duplicate applications are blocked.
- **Resume Tracking:** Select and persist resume PDF status per student account (`spp_resumes_v1` in `localStorage` or upload via Servlet on Tomcat).
- **Live Readiness Chart:** Interactive `Chart.js` bar chart tracking **CGPA %**, **Drive Eligibility %**, **Resume Ready %**, and **Applications %**.
- **Success Story Submission:** Submit placement experiences (`company`, `role`, `packageLpa`, `text`) which go directly to the Admin Dashboard with status **`PENDING`**.

### 👨‍🏫 For Faculty Coordinators
- **Department Overview:** KPI cards for department students, eligible count, mock labs, and placement percentage.
- **Student Readiness Table:** Monitor student branch, CGPA, resume upload status, and drive eligibility.
- **Active Drives (Read-Only):** View all drives published by the Placement Admin including CTC, minimum CGPA, eligible branches, and deadlines.

### 🛡️ For Placement Admins
- **Company & Drive Management:** Publish new campus drives (company, role, package/CTC, minimum CGPA, eligible branches) which immediately appear in both **Student** and **Faculty** dashboards.
- **Candidate Shortlisting & Selection:** Review all student applications and update candidate status live (`APPLIED` → `SHORTLISTED` → `SELECTED` / `REJECTED`).
- **Success Story Moderation:** Review **`PENDING`** stories submitted by students and click **Approve** (immediately publishes to the public **Home** page) or **Reject**.
- **Visual Placement Analytics:** Live `Chart.js` **Doughnut chart** (Overall Placement Status) and **Branch-wise Bar chart** (Applied vs. Selected).

<br>

---

## 🏗️ System Architecture

The portal follows a clean layered design supporting both **Static GitHub Pages Mode** and **Full-Stack Java/Tomcat Mode**.

### 🎯 High-Level Architecture Diagram

```mermaid
graph TB
    subgraph "Presentation Layer"
        A["Student Portal<br/>Bootstrap 5 • Chart.js"]
        B["Faculty Portal<br/>Bootstrap 5 • Tables"]
        C["Admin Portal<br/>Bootstrap 5 • Analytics"]
        D["Public Home Page<br/>5-Step Process • Stats • Stories"]
    end

    A & B & C & D --> E["Web Browser"]

    subgraph "Mode 1: GitHub Pages (Static)"
        E --> F["index.html SPA<br/>Vanilla JS Controller"]
        F --> G[("Browser localStorage<br/>spp_users_v1 • spp_drives_v1<br/>spp_applications_v1 • spp_stories_v1")]
    end

    subgraph "Mode 2: Local / Server (Dynamic)"
        E --> H["Apache Tomcat 9.0.58<br/>JSP & Java Servlets"]
        H --> I["DAO &amp; JDBC Layer"]
        I --> J[("MySQL Database<br/>placement_db")]
    end

    style A fill:#e1f5fe,stroke:#0b2545
    style B fill:#e8f5e9,stroke:#166534
    style C fill:#fff3e0,stroke:#92400e
    style D fill:#f3e5f5,stroke:#6b21a8

```

### 🔄 End-to-End Approval & Drive Workflow

```mermaid
flowchart LR
    Admin["Admin Dashboard"] -->|1. Publish New Drive| Drives[("Drives Store<br/>spp_drives_v1 / jobs")]
    Drives -->|2. Auto Eligibility Check| Student["Student Dashboard"]
    Student -->|3. Apply Once| Apps[("Applications Store<br/>spp_applications_v1 / applications")]
    Apps -->|4. Shortlist / Select| Admin
    Student -->|5. Submit Story| Pending["PENDING Story"]
    Pending -->|6. Moderate| Admin
    Admin -->|7. Approve| Home["Home Page<br/>Approved Success Stories"]

```

---

## 🗄️ Data Model (`localStorage` & MySQL)

| Entity | `localStorage` Key (GitHub Pages) | MySQL Table (Tomcat 9) | Key Fields |
| --- | --- | --- | --- |
| **Users** | `spp_users_v1` | `users` | `userId`, `role`, `fullName`, `email`, `password`, `department`, `cgpa`, `skills` |
| **Active Session** | `spp_active_user_v1` | `HttpSession` | `userId`, `fullName`, `email`, `role`, `department`, `cgpa` |
| **Job Drives** | `spp_drives_v1` | `jobs` | `id`, `company`, `role`, `pkg`, `minCgpa`, `branches`, `deadline` |
| **Applications** | `spp_applications_v1` | `applications` | `id`, `driveId`, `company`, `role`, `studentName`, `studentEmail`, `dept`, `cgpa`, `status`, `appliedAt` |
| **Success Stories** | `spp_stories_v1` | `success_stories` | `id`, `studentName`, `studentEmail`, `company`, `role`, `packageLpa`, `text`, `status`, `createdAt` |
| **Resumes** | `spp_resumes_v1` | `resumes` | `email` → `fileName` |

### ER Relationship Overview

```mermaid
erDiagram
    USERS ||--o{ APPLICATIONS : submits
    JOBS ||--o{ APPLICATIONS : receives
    USERS ||--o{ SUCCESS_STORIES : writes
    USERS ||--o| RESUMES : uploads

    USERS {
        string userId PK
        string role
        string fullName
        string email UK
        string department
        double cgpa
    }
    JOBS {
        string id PK
        string company
        string role
        string pkg
        double minCgpa
        string branches
        string deadline
    }
    APPLICATIONS {
        string id PK
        string driveId FK
        string studentEmail FK
        string status
    }
    SUCCESS_STORIES {
        string id PK
        string studentEmail FK
        string company
        string packageLpa
        string status
    }

```

---

## 🔐 Role-Based Registration Codes

When creating staff accounts on the **Create Account** screen:

| Role | Access Code |
| --- | --- |
| **Student** | *No code required* |
| **Faculty** | `FACULTY2026` |
| **Admin** | `ADMIN2026` |

---

## 🛡️ Security & Bug Fixes Included

* **XSS Prevention:** All dynamic fields rendered into `innerHTML` (`studentName`, `company`, `role`, `text`, `status`, `branches`, etc.) are sanitized via `escapeHtml()`.
* **Duplicate Application Guard:** Strict ID matching (`String(a.driveId) === String(driveId)`) prevents a student from applying to the same drive twice.
* **Persistent Resume State:** Selected resume PDF file names are persisted per student email in `spp_resumes_v1` and survive page reloads.
* **Branch Normalization:** Case-insensitive and whitespace-safe branch filtering (handles `ALL` and custom branch lists).
* **Dynamic KPI & Chart Sync:** All KPI counters (`Open Drives`, `Applications`, `Active Drives`, `Selected`, `Pending Stories`, `Highest CTC`) and `Chart.js` visualizations update live on every action.

---

## ⚙️ Running & Deploying

### Option 1: GitHub Pages (Frontend / `localStorage` Mode)

1. Push `index.html` and `README.md` to the `main` branch.
2. Open your repository **Settings → Pages** and select branch `main` (root `/`).
3. Visit:
```text
[https://roshini-296.github.io/StudentPlacementPortal/](https://roshini-296.github.io/StudentPlacementPortal/)

```


4. *(Optional)* To reset all saved demo data, open Browser DevTools (`F12` → **Console**) and run:
```js
localStorage.clear();
location.reload();

```



### Option 2: Ubuntu Linux + Apache Tomcat 9 + MySQL

1. Ensure MySQL (`placement_db`) and Apache Tomcat 9 (`9.0.58`) are installed and running.
2. Place `mysql-connector-java` in your webapp `WEB-INF/lib/` and configure `DBConnection`.
3. Compile the Java source files (`javac`) and package `StudentPlacementPortal.war` (`jar`).
4. Deploy the WAR file to `/var/lib/tomcat9/webapps/` and restart Tomcat:
```bash
sudo cp StudentPlacementPortal.war /var/lib/tomcat9/webapps/
sudo systemctl restart tomcat9

```


5. Open `http://localhost:8080/StudentPlacementPortal/`.

---

## 📁 Project Structure

```text
StudentPlacementPortal/
├── index.html                  # Complete SPA for GitHub Pages (Home, Login, Register, Student, Admin, Faculty)
├── README.md                   # Complete project documentation
└── src/                        # Java / JSP / Servlet backend (for Apache Tomcat 9)
    ├── com/placement/dao/      # Data Access Objects (e.g., JobDAO)
    ├── com/placement/model/    # POJO models (e.g., Job)
    ├── com/placement/util/     # JDBC DBConnection helper
    └── webapp/
        ├── student_dashboard.jsp
        ├── faculty_dashboard.jsp
        └── admin_dashboard.jsp

```

---

## 🔮 Future Enhancements

* Real email notifications for shortlisting and interview schedules.
* Cloud/S3/Google Drive resume storage integration for the static demo.
* CSV/Excel bulk export of eligible and selected students for T&P Cell reporting.
* Pagination, search, and multi-filter support for large campus drive lists.

---
