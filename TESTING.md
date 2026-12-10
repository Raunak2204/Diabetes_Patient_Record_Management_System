# Manual Testing Guide — Diabetes Patient Record Management System (DPRMS)

Use this checklist to verify all security, role-based access, clinical workflow, and audit trail requirements on a running Tomcat 10.1+ + MySQL 8 instance.

## Prerequisites
- Database initialized with `database/schema.sql` and `database/seed.sql`
- Demo Doctor login: `drsample` / `Doctor@123`
- Demo Nurse login: `nurse01` / `Nurse@123`
- Application deployed at `http://localhost:8080/dprms/`

## Manual Test Cases

| ID | Action | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| TC1 | Open `/login`, enter valid Doctor credentials (`drsample` / `Doctor@123`) and click Sign In. Repeat with Nurse (`nurse01` / `Nurse@123`). | User logs in, session is created with correct role badge, and user lands on the Patients directory (`/patients`). | | |
| TC2 | On `/login`, enter `drsample` with a wrong password (e.g., `wrongpass`) and submit. Check `users.failed_attempts` in MySQL. | Red error message `"Invalid username or password. This attempt has been recorded."` is shown; `failed_attempts` increments by 1 in `users`. | | |
| TC3 | Run `SELECT id, username, password_hash, role FROM users;` in MySQL. | `password_hash` stores only jBCrypt hashes starting with `$2a$` (no plaintext passwords). | | |
| TC4 | Log in as `nurse01` and inspect navbar/patient list; then manually navigate to `/patients/add` and `/patients/edit?id=101`. | Add/Edit buttons are hidden from Nurse UI; direct URL access returns HTTP 403 `"Access Restricted"` and no DB change occurs. | | |
| TC5 | While logged in as `nurse01`, manually navigate to `/audit` and `/patients/archived`. | Both routes return HTTP 403 `"Access Restricted"`; Nurse cannot view the audit log or archived list. | | |
| TC6 | Log in as `drsample` and open `Add Patient` (`/patients/add`), `Medicines and Allergies` (`/medicines?patientId=101`), and `Audit Log` (`/audit`). | All three pages open normally with HTTP 200 and display Doctor controls. | | |
| TC7 | As `drsample`, add a new dummy patient (e.g., `Test Patient`, age `42`, `Male`, `9000000001`, `Type 2`) and search for the patient by name and by ID on `/patients`. | Patient is saved with `status = 'ACTIVE'` and appears in both name and ID search results. | | |
| TC8 | Open a patient profile (`/patients/view?id=101`), then open `/audit`. | A `VIEW` audit entry appears in `audit_log` with the current user, role, patient ID `101`, and timestamp. | | |
| TC9 | Open `/readings/add?patientId=101` (as Doctor or Nurse) and add one `Fasting`, one `After meal`, and one `Random` reading. | All three readings save with `added_by` set to the logged-in user and appear on the profile and graph. | | |
| TC10 | View graph (`/readings/graph?patientId=101`) containing a `Fasting` reading above `126` mg/dL (e.g., `154.0`). | The point is drawn larger in **red** on the Chart.js graph (above the dashed `126` line) and shows a red `"Abnormal"` badge in the table. | | |
| TC11 | View graph (`/readings/graph?patientId=101`) containing a reading below `70` mg/dL (e.g., `62.0`). | The point is drawn larger in **red** on the Chart.js graph (below the dashed `70` line) and shows a red `"Abnormal"` badge in the table. | | |
| TC12 | As `drsample`, open `/medicines?patientId=101`, add a medicine (name, dose, start date), and update allergies and doctor's notes. | Medicine appears in the table, allergies/notes update on the patient profile, and `ADD` + `EDIT` entries appear in `audit_log`. | | |
| TC13 | As `drsample`, open an `ACTIVE` patient profile, click `Archive Patient`, and confirm in the modal. Check `patients` row in MySQL. | Success banner `"Patient archived. Nothing has been deleted; the record remains searchable."` appears; DB sets `status='ARCHIVED'`, `archived_by`, and `archived_on`. | | |
| TC14 | Search for the archived patient on `/patients` (with status `All`) and inspect all pages/menus/code. | Archived patient appears in search results and can be viewed; no Delete button, endpoint, or SQL `DELETE` exists anywhere. | | |
| TC15 | Perform one `VIEW` (profile), one `ADD` (patient or reading), one `EDIT` (patient or allergies), and one `ARCHIVE` action, then inspect `/audit`. | Each action produces one corresponding entry (`VIEW`, `ADD`, `EDIT`, `ARCHIVE`) with coloured badge, newest first. | | |
| TC16 | Type SQL injection payloads (e.g., `' OR '1'='1` or `101; DROP TABLE patients;--`) into the login username field and the patient search box. | Login rejects the payload safely; patient search treats it as literal text (`0` matches) with no SQL error or data leak. | | |
