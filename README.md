

```markdown
# 🎓 Student Placement Portal — Training & Placement Cell

A full-stack campus placement management platform built with **Java Servlets, JSP, JDBC, MySQL & Apache Tomcat 9**, along with a zero-backend **GitHub Pages (`localStorage`)** interactive frontend so every dashboard works seamlessly both locally and online.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JSP & Servlets](https://img.shields.io/badge/JSP%20%26%20Servlets-007396?style=for-the-badge)
![Apache Tomcat](https://img.shields.io/badge/Apache%20Tomcat-9.0.58-F8DC75?style=for-the-badge&logo=apachetomcat&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5.3.3-7952B3?style=for-the-badge&logo=bootstrap&logoColor=white)
![Chart.js](https://img.shields.io/badge/Chart.js-4.4.4-FF6384?style=for-the-badge&logo=chartdotjs&logoColor=white)
![GitHub Pages](https://img.shields.io/badge/GitHub%20Pages-localStorage-222222?style=for-the-badge&logo=githubpages&logoColor=white)

---

## 🔗 Live Demo & Repository

- **GitHub Pages (Frontend / `localStorage` Mode):** [https://roshini-296.github.io/StudentPlacementPortal/](https://roshini-296.github.io/StudentPlacementPortal/)
- **Local Tomcat 9 Deployment:** `http://localhost:8080/StudentPlacementPortal/`
- **GitHub Repository:** [https://github.com/roshini-296/StudentPlacementPortal](https://github.com/roshini-296/StudentPlacementPortal)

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

---

## 🏗️ System Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        A["Student Portal (Bootstrap 5 + Chart.js)"]
        B["Faculty Portal (Bootstrap 5 + Tables)"]
        C["Admin Portal (Bootstrap 5 + Analytics)"]
        D["Public Home Page (Stats + Stories)"]
    end

    A & B & C & D --> E["Web Browser"]

    subgraph "Mode 1: GitHub Pages (Static)"
        E --> F["index.html SPA (Vanilla JS)"]
        F --> G[("Browser localStorage")]
    end

    subgraph "Mode 2: Local / Server (Dynamic)"
        E --> H["Apache Tomcat 9.0.58 (JSP & Servlets)"]
        H --> I["DAO & JDBC Layer"]
        I --> J[("MySQL Database (placement_db)")]
    end

```

### 🔄 End-to-End Approval & Drive Workflow

```mermaid
flowchart LR
    Admin["Admin Dashboard"] -->|1. Publish New Drive| Drives[("Drives Store")]
    Drives -->|2. Auto Eligibility Check| Student["Student Dashboard"]
    Student -->|3. Apply Once| Apps[("Applications Store")]
    Apps -->|4. Shortlist / Select| Admin
    Student -->|5. Submit Story| Pending["PENDING Story"]
    Pending -->|6. Moderate| Admin
    Admin -->|7. Approve| Home["Home Success Stories"]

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

---

## 🔐 Role-Based Registration Codes

| Role | Access Code |
| --- | --- |
| **Student** | *No code required* |
| **Faculty** | `FACULTY2026` |
| **Admin** | `ADMIN2026` |

---

## 🛡️ Security & Bug Fixes Included

* **XSS Prevention:** All dynamic fields rendered into `innerHTML` are sanitized via `escapeHtml()`.
* **Duplicate Application Guard:** Strict ID matching (`String(a.driveId) === String(driveId)`) prevents a student from applying to the same drive twice.
* **Persistent Resume State:** Selected resume PDF file names are persisted per student email in `spp_resumes_v1` and survive page reloads.
* **Branch Normalization:** Case-insensitive and whitespace-safe branch filtering (handles `ALL` and custom branch lists).
* **Dynamic KPI & Chart Sync:** All KPI counters and `Chart.js` visualizations update live on every action.

---

## ⚙️ Running & Deploying

### Option 1: GitHub Pages (Frontend / `localStorage` Mode)

1. Push `index.html` and `README.md` to the `main` branch.
2. Open **Settings → Pages** and select branch `main` (root `/`).
3. Visit `[https://roshini-296.github.io/StudentPlacementPortal/](https://roshini-296.github.io/StudentPlacementPortal/)`.
4. *(Optional)* To reset demo data, open DevTools (`F12` → **Console**) and run:
```js
localStorage.clear();
location.reload();

```



### Option 2: Ubuntu Linux + Apache Tomcat 9 + MySQL

1. Ensure MySQL (`placement_db`) and Apache Tomcat 9 (`9.0.58`) are installed and running.
2. Place `mysql-connector-java` in `WEB-INF/lib/` and configure `DBConnection`.
3. Compile the Java source files (`javac`) and package `StudentPlacementPortal.war` (`jar`).
4. Deploy to `/var/lib/tomcat9/webapps/` and restart Tomcat:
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

Built for the **Training & Placement Cell** · Maintained by [roshini-296](https://www.google.com/search?q=https://github.com/roshini-296)

```

```
