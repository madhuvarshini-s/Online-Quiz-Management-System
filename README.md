# Online Quiz Management System

A layered, secure, server-timed **Online Quiz Management System** built with **Java 17**, **Spring MVC 6 (no Spring Boot)**, **JSP / JSTL 3.0**, **Spring JDBC**, **MySQL 8**, **HikariCP**, **BCrypt**, and **Apache Tomcat 10.1**.

---

## Features

### Admin Module
- Secure admin login (`/admin/login`) with BCrypt and session hardening
- Dashboard summary cards (total quizzes, published quizzes, registered students, total attempts)
- Create, edit, and delete quizzes with confirmation
- Configure quiz duration (minutes), total marks, and pass percentage
- Add multiple-choice questions with **exact 4 options and 1 correct answer** validation
- Publish and close quizzes
- View registered students and individual student result histories
- View quiz-wise results, unique students attempted, average & highest percentage, and pass count
- Inspect full question-by-question answer reviews

### Student Module
- Self-registration (`/register`) and secure login (`/login`)
- Student dashboard showing available published quizzes and recent attempts
- Quiz instructions page before starting
- Timed exam interface with live countdown timer & question navigator palette
- Automatic answer saving via AJAX with CSRF token validation
- Timer continuity across page refreshes (computed from MySQL UTC `expires_at`)
- Automatic submission when time expires + duplicate-submission prevention
- Instant score, percentage, pass/fail status, and answer review after submission
- Complete attempt history with multiple attempts supported

### Security Highlights
- **BCrypt** password hashing (`org.mindrot:jbcrypt`, work factor 12)
- **Session fixation protection** (invalidates old session & regenerates CSRF token on login)
- **Role-Based Access Control (`AuthFilter`)**: students cannot access `/admin/**`; admins cannot access `/student/**`; students cannot view other students' attempts
- **Synchronizer-token CSRF protection (`CsrfFilter`)** on every state-changing request
- **Parameterized JDBC queries** everywhere (SQL injection prevention)
- **No answer-key leakage**: `QuestionDao.findByQuizIdForStudent()` never selects `is_correct`
- **No scriptlets or SQL inside JSPs**; all output escaped via `<c:out>`

---

## Technology Stack

| Layer | Technology |
| :--- | :--- |
| Language | Java 17 |
| Web Framework | Spring Framework 6.1.14 (Spring MVC — **no Spring Boot**) |
| View Layer | JSP, Jakarta JSTL 3.0, HTML5, CSS3, Vanilla JavaScript |
| Persistence | Spring JDBC (`JdbcTemplate`, `@Transactional`), HikariCP |
| Database | MySQL 8.x (`online_quiz_db`) |
| Server | Apache Tomcat 10.1 (Jakarta Servlet 6.0 / JSP 3.1) |
| Build Tool | Maven (WAR packaging) |
| Security | BCrypt (`jbcrypt`), HttpOnly sessions, CSRF tokens, RBAC filters |

---

## Quick Setup Guide (Eclipse + MySQL + Tomcat 10.1)

### 1. Create the MySQL Database & Tables
Open MySQL Workbench (or CLI) and execute:

```sql
source database/schema.sql;
```

This creates `online_quiz_db` with all 6 tables:
`users`, `quizzes`, `questions`, `question_options`, `quiz_attempts`, `student_answers`.

### 2. Configure Database Credentials
Edit `src/main/resources/db.properties` and replace `YOUR_MYSQL_PASSWORD` with your local MySQL password (this file is gitignored):

```properties
db.url=jdbc:mysql://localhost:3306/online_quiz_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true
db.username=root
db.password=YOUR_LOCAL_PASSWORD
```

Alternatively, pass environment variables: `QUIZ_DB_URL`, `QUIZ_DB_USERNAME`, `QUIZ_DB_PASSWORD`.

### 3. Create the Initial Admin Account (No Hardcoded Credentials)
**Option A (Recommended):** Set environment variables before starting Tomcat (in Eclipse: **Servers → Double-click Tomcat v10.1 → Open launch configuration → Environment tab**):
- `QUIZ_ADMIN_NAME` = `System Admin`
- `QUIZ_ADMIN_EMAIL` = `admin@example.com`
- `QUIZ_ADMIN_PASSWORD` = `<choose-strong-password-min-8-chars>`

`AdminAccountBootstrap` will safely hash the password with BCrypt and insert the admin account on startup (only if it does not already exist).

**Option B (Manual SQL):** Generate a BCrypt hash using `com.quiz.service.PasswordUtil` `main()` method and run:

```sql
INSERT INTO users (name, email, password, role)
VALUES ('System Admin', 'admin@example.com', '<BCRYPT_HASH>', 'ADMIN');
```

### 4. Import & Run in Eclipse
1. **File → Import... → Maven → Existing Maven Projects → Browse** to this project folder → **Finish**.
2. Right-click project → **Maven → Update Project... (`Alt+F5`)** → **OK**.
3. Verify **Properties → Deployment Assembly** includes **Maven Dependencies → `WEB-INF/lib`**.
4. Right-click project → **Run As → Run on Server** → select **Apache Tomcat v10.1 Server** → **Finish**.
5. Open: `http://localhost:8080/online-quiz/`

---

## Command-Line Build

```bash
mvn clean package
```

Deploy the generated `target/online-quiz.war` into Tomcat 10.1's `webapps/` folder.

---

## Documentation
- [Architecture & ER Diagram](docs/ARCHITECTURE.md)
- [Testing Checklist, Viva Guide & Resume Summary](docs/TESTING_AND_VIVA.md)
