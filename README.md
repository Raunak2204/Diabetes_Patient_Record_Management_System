# Diabetes Patient Record Management System (DPRMS)

A clinic Electronic Health Record (EHR) web application built with **Java 17**, **Jakarta Servlets & JSP (Tomcat 10.1+)**, **JSTL 3.0**, **MySQL 8 (JDBC)**, **jBCrypt**, **Bootstrap 5**, and **Chart.js**.

## Live Demo
- **Live App:** [Diabetes Patient Record Management System](https://diabetes-patient-record-management-system.onrender.com)
- **Note:** Hosted on Render's free tier, so the first visit after inactivity may take 30–60 seconds to wake up.

### Demo Accounts
| Role | Username | Password |
| :--- | :--- | :--- |
| Doctor | `drsample` | `Doctor@123` |
| Nurse | `nurse01` | `Nurse@123` |

---

## Core Clinic Principles
1. **Role-Based Access Control (Doctor vs. Nurse):** Checked inside every servlet on the server side (`RoleUtil`) as well as in navigation menus. Unauthorized access returns HTTP 403 (`Access Restricted`).
2. **Complete Audit Trail:** Every `VIEW`, `ADD`, `EDIT`, and `ARCHIVE` action is recorded through `AuditLogger.log(userId, role, patientId, action)`.
3. **No Deletion (Archive-Only):** Patient records are never deleted. Inactive records are marked `ARCHIVED` with `archived_by` and `archived_on` and remain searchable.

---

## Tech Stack
- **JDK:** 17 (compiles cleanly with `--release 17`)
- **Build Tool:** Apache Maven (`war` packaging, outputs `target/dprms.war`)
- **Server:** Apache Tomcat 10.1+ (Jakarta EE 10 / `jakarta.*` namespace)
- **Database:** MySQL 8 (`mysql-connector-j`)
- **Security:** `jBCrypt` password hashing + `PreparedStatement` for all SQL + `<c:out>` XSS escaping
- **Frontend:** HTML, CSS, Bootstrap 5, Chart.js 4

---

## Project Structure
```text
├── pom.xml                     # Maven WAR build configured for backend/ + frontend/
├── README.md
├── TESTING.md                  # 16 manual test cases (TC1–TC16)
├── database/
│   ├── schema.sql              # Creates dprms database & 5 tables
│   └── seed.sql                # Dummy clinic data (users, 6 patients, readings, medicines, audit logs)
├── backend/
│   └── src/
│       ├── main/java/com/dprms/
│       │   ├── model/          # User, Patient, Reading, Medicine, AuditEntry
│       │   ├── dao/            # UserDAO, PatientDAO, ReadingDAO, MedicineDAO, AuditDAO
│       │   ├── util/           # DBUtil, PasswordUtil, ReadingClassifier, AuditLogger, RoleUtil
│       │   ├── filter/         # AuthFilter (protects all routes except /login and /assets/*)
│       │   └── servlet/        # MVC controllers for auth, patients, readings, medicines, audit
│       ├── main/resources/
│       │   └── db.properties   # Single config file for MySQL credentials
│       └── test/java/com/dprms/ # JUnit 5 unit tests for ReadingClassifier & PasswordUtil
└── frontend/
    ├── index.jsp               # Entry redirect to /patients
    ├── assets/css/             # style.css (navy, green, red clinic theme)
    └── WEB-INF/
        ├── web.xml             # Jakarta EE 10 deployment descriptor
        └── views/              # JSP views & shared header/footer fragments
```

---

## Setup & Installation

### 1. Prerequisites
- **Java JDK 17** or newer installed
- **Apache Maven 3.9+** installed
- **MySQL 8.x** server running locally
- **Apache Tomcat 10.1+** (must be Tomcat 10.1+, because this app uses `jakarta.servlet.*`)

### 2. Initialize MySQL Database
Run `database/schema.sql` and `database/seed.sql` against your MySQL 8 server:
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```
This creates the `dprms` database with 5 tables (`users`, `patients`, `readings`, `medicines`, `audit_log`) and loads **dummy-only** clinic data (including 6 dummy patients `101`–`106` and 7 blood sugar readings for patient `101`).

### 3. Configure Database Credentials (One Place)
Edit `backend/src/main/resources/db.properties` to match your local MySQL username and password (for cloud/Docker deployments using `Dockerfile`, you can instead set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables, which override `db.properties`):
```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/dprms?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=root
```

### 4. Build the WAR File
From the project root directory, run:
```bash
mvn clean package
```
This runs unit tests and produces `target/dprms.war`.

### 5. Deploy to Apache Tomcat 10.1+
1. Copy `target/dprms.war` into your Tomcat `webapps/` folder.
2. Start Tomcat (`bin/startup.bat` on Windows or `bin/startup.sh` on Linux/macOS).
3. Open your browser and visit:
   `http://localhost:8080/dprms/`

> **Quick Local Launcher (Windows):** If MySQL 8.4 and Tomcat 10.1 are installed in `C:\dprms-servers\`, you can double-click `start-website.bat` to start both servers and open `http://localhost:8080/dprms/`, and `stop-website.bat` to shut them down cleanly.

---

## Demo Login Credentials (Dummy Data Only)

| Role | Username | Password | Allowed Actions |
|---|---|---|---|
| **Doctor** | `drsample` | `Doctor@123` | Add/edit patients, add readings, manage medicines/allergies/notes, archive patients, view archived list, view audit log, search/view patients, view graph |
| **Nurse** | `nurse01` | `Nurse@123` | Search/view patients, view graph, add blood sugar readings only |

> **Note:** Passwords in `seed.sql` are stored strictly as jBCrypt hashes (`$2a$10$...`). All patient records in `seed.sql` are fictional dummy data created for academic demonstration.
