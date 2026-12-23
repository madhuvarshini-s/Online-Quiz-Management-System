# Testing Checklist, Viva Guide & Resume Summary

## 1. End-to-End Testing Checklist

### Admin Module
- [ ] Start Tomcat with `QUIZ_ADMIN_EMAIL` / `QUIZ_ADMIN_PASSWORD` → log in at `/admin/login`.
- [ ] Wrong password or student credentials at `/admin/login` are rejected.
- [ ] Create a quiz (e.g., *Java Programming*, 20 marks, 2 minutes, 50% pass) → status is `DRAFT`.
- [ ] Try publishing with 0 questions → blocked with validation message.
- [ ] Add questions with 4 options and 1 correct option using **Save & Add Another**.
- [ ] Edit quiz details and verify updated values persist after reload.
- [ ] Publish quiz → status becomes `PUBLISHED`.
- [ ] Close quiz → students can no longer start new attempts.
- [ ] Delete a quiz → confirm prompt appears; quiz and dependent rows cascade-delete cleanly.
- [ ] Verify Registered Students, Individual Student Results, and Quiz-Wise Results pages.

### Student Module & Timer Verification
- [ ] Register a student account at `/register`; verify password in MySQL `users.password` starts with `$2a$12$` (BCrypt).
- [ ] Registering duplicate email shows clear error.
- [ ] Log in as student → see published quizzes on dashboard.
- [ ] Open Quiz Instructions → click **Start Quiz Now**.
- [ ] Inspect `quiz_attempts` in MySQL: `started_at` and `expires_at` are populated in UTC, `status = 'IN_PROGRESS'`.
- [ ] Inspect browser page source/DOM on Attend Quiz page: verify **no correct-answer flags** are sent to the browser.
- [ ] Select options → verify `"All changes saved"` appears and rows exist in `student_answers`.
- [ ] **Refresh the browser mid-quiz** → verify timer continues from server `expires_at` and all saved options remain checked and green in the navigator palette.
- [ ] **Change the computer's system clock** backward → verify server still enforces true expiry time on save and submit.
- [ ] Wait for timer to hit `00:00` → verify quiz auto-submits, redirects to Result page, and displays score, percentage, and PASS/FAIL.
- [ ] Try posting an answer or submitting again after submission → blocked / idempotent (no duplicate submissions or score changes).
- [ ] Start a second attempt on the same quiz → allowed and tracked independently in History.

### Role-Based Access Control & Security
- [ ] While logged in as `STUDENT`, visit `/admin/dashboard` → receives `403 Access Denied`.
- [ ] While logged in as `ADMIN`, visit `/student/dashboard` → receives `403 Access Denied`.
- [ ] While logged in as Student A, visit `/student/attempts/<StudentB_attemptId>/result` → receives `403 Access Denied`.
- [ ] Submit a `POST` form with an altered/missing `_csrf` token → receives `403 Security Validation Failed`.
- [ ] Click **Sign Out** and press browser **Back** → protected pages are not served from cache.

---

## 2. College Viva Q&A

**Q1: Why did you use Spring MVC instead of Spring Boot?**
Spring MVC without Spring Boot exposes the core architecture explicitly—`DispatcherServlet`, `HandlerMapping`, `InternalResourceViewResolver`, `RootConfig` vs. `WebMvcConfig`, `DataSource`, and `JdbcTemplate`—giving full control over WAR deployment to Apache Tomcat 10.1.

**Q2: How does your project prevent students from cheating with the timer?**
The browser countdown timer is only for display. When a student starts a quiz, the server writes UTC `started_at` and `expires_at` to MySQL. On every page refresh, AJAX answer save, and submit request, `AttemptService` compares `Instant.now()` on the server against `expires_at` inside a database transaction (`SELECT ... FOR UPDATE`). Modifying the browser clock or JavaScript cannot extend the quiz.

**Q3: How do you prevent duplicate submissions when a student clicks Submit right as the timer hits zero?**
Inside `AttemptService.finalizeAttemptLocked(...)`, we lock the row with `SELECT ... FOR UPDATE` and execute a conditional `UPDATE quiz_attempts ... WHERE attempt_id = ? AND status = 'IN_PROGRESS'`. The first request transitions the row to `SUBMITTED`; the second request sees `SUBMITTED` and returns cleanly without re-grading.

**Q4: How do you ensure correct answers cannot be inspected in the browser's DevTools?**
`QuestionDao.findByQuizIdForStudent()` executes a separate SQL query that omits the `is_correct` column completely. Answer keys are only queried inside `StudentAnswerDao.calculateScore()` and `findReviewByAttempt()` after submission.

**Q5: How are passwords and requests secured?**
Passwords use BCrypt (`jbcrypt`, cost 12) with automatic salting. SQL queries use parameterized `?` placeholders via `JdbcTemplate` to prevent SQL injection. JSP output uses `<c:out>` to prevent XSS. State-changing requests require a session-bound synchronizer CSRF token, sessions regenerate on login to stop session fixation, and `AuthFilter` enforces strict RBAC.

**Q6: Why Jakarta (`jakarta.servlet.*`) instead of `javax.servlet.*`?**
Apache Tomcat 10.1 implements Jakarta EE 10 (Servlet 6.0 / JSP 3.1 / JSTL 3.0), which migrated packages from `javax.*` to `jakarta.*`. Spring Framework 6.x natively targets Jakarta EE.

---

## 3. Resume-Ready Project Description

**Online Quiz Management System** | *Java 17, Spring MVC 6, Spring JDBC, MySQL, JSP, Tomcat 10.1, Maven*
- Architected a layered full-stack web application (Controller–Service–DAO–Model) with role-based Admin and Student portals deployed as a Maven WAR on Apache Tomcat 10.1.
- Engineered a **server-authoritative exam timer** using MySQL UTC timestamps, AJAX answer auto-saving, row-level locking (`SELECT ... FOR UPDATE`), automatic expiry submission, and idempotent grading to prevent duplicate submissions.
- Implemented defense-in-depth security: BCrypt password hashing, session fixation protection, synchronizer-token CSRF protection, strict RBAC filters, XSS-safe JSP rendering, parameterized JDBC queries, and zero answer-key leakage before submission.
