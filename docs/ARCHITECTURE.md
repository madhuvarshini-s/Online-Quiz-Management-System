# Architecture & Database Design

## 1. Layered Spring MVC Request Flow

```mermaid
flowchart LR
    B["Browser (JSP / HTML5 / CSS3 / JS)"] --> F1["CharacterEncodingFilter (UTF-8)"]
    F1 --> F2["AuthFilter (Session + RBAC)"]
    F2 --> F3["CsrfFilter (Token Check)"]
    F3 --> DS["DispatcherServlet"]
    DS --> HM["HandlerMapping"]
    HM --> C["Controller Layer"]
    C --> S["Service Layer (@Transactional)"]
    S --> D["DAO Layer (JdbcTemplate)"]
    D --> DB[("MySQL: online_quiz_db")]
    DB --> D --> S --> C
    C -->|"ModelAndView"| DS
    DS --> VR["InternalResourceViewResolver"]
    VR --> JSP["JSP View (/WEB-INF/views/*.jsp)"]
    JSP -->|"Escaped HTML"| B
```

### Key Spring MVC Components
- **`AppInitializer`**: Replaces `web.xml` via `AbstractAnnotationConfigDispatcherServletInitializer` (Servlet 6.0 container startup).
- **`RootConfig`**: Loads `db.properties`, initializes HikariCP `DataSource`, `JdbcTemplate`, `DataSourceTransactionManager`, and scans `dao`, `service`, and `config` packages.
- **`WebMvcConfig`**: Enables `@EnableWebMvc`, scans `controller` and `exception`, configures `InternalResourceViewResolver` (`/WEB-INF/views/` + `.jsp`), and maps `/assets/**`.
- **`DispatcherServlet`**: Front Controller routing every request to the right handler.
- **`GlobalExceptionHandler`**: `@ControllerAdvice` converting exceptions to clean error views (or JSON for AJAX requests).

---

## 2. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    USERS ||--o{ QUIZZES : "creates"
    USERS ||--o{ QUIZ_ATTEMPTS : "attempts"
    QUIZZES ||--o{ QUESTIONS : "contains"
    QUIZZES ||--o{ QUIZ_ATTEMPTS : "has"
    QUESTIONS ||--o{ QUESTION_OPTIONS : "has exactly 4"
    QUIZ_ATTEMPTS ||--o{ STUDENT_ANSWERS : "records"
    QUESTIONS ||--o{ STUDENT_ANSWERS : "answered in"
    QUESTION_OPTIONS ||--o{ STUDENT_ANSWERS : "selected as"

    USERS {
        bigint user_id PK
        varchar name
        varchar email UK
        varchar password
        enum role "ADMIN | STUDENT"
        timestamp created_at
    }
    QUIZZES {
        bigint quiz_id PK
        varchar title
        text description
        int duration_minutes
        decimal total_marks
        decimal pass_percentage
        enum status "DRAFT | PUBLISHED | CLOSED"
        bigint created_by FK
        timestamp created_at
    }
    QUESTIONS {
        bigint question_id PK
        bigint quiz_id FK
        text question_text
        decimal marks
    }
    QUESTION_OPTIONS {
        bigint option_id PK
        bigint question_id FK
        varchar option_text
        tinyint is_correct
    }
    QUIZ_ATTEMPTS {
        bigint attempt_id PK
        bigint quiz_id FK
        bigint student_id FK
        datetime started_at
        datetime expires_at
        datetime submitted_at
        decimal score
        decimal percentage
        enum status "IN_PROGRESS | SUBMITTED"
    }
    STUDENT_ANSWERS {
        bigint answer_id PK
        bigint attempt_id FK
        bigint question_id FK
        bigint selected_option_id FK
    }
```

---

## 3. Server-Authoritative Timer Sequence

```mermaid
sequenceDiagram
    participant S as Student Browser
    participant C as StudentController
    participant SVC as AttemptService
    participant DB as MySQL

    S->>C: POST /student/quizzes/{id}/start
    C->>SVC: startOrResumeAttempt(quizId, studentId)
    SVC->>DB: INSERT quiz_attempts (started_at=UTC now, expires_at=now+duration)
    C-->>S: Redirect /student/attempts/{attemptId}

    S->>C: GET /student/attempts/{attemptId}
    C->>SVC: getAttemptForExam() + getQuestionsForStudent() (NO is_correct!)
    C-->>S: attend-quiz.jsp with server remainingSeconds

    S->>C: POST /student/attempts/{attemptId}/answer (AJAX + X-CSRF-Token)
    C->>SVC: saveAnswer() [SELECT ... FOR UPDATE]
    SVC->>DB: Verify status=IN_PROGRESS & now < expires_at & ownership
    SVC->>DB: UPSERT student_answers
    C-->>S: JSON { saved: true, remainingSeconds: ... }

    Note over S: On refresh: saved answers & server remainingSeconds restored

    S->>C: POST /student/attempts/{attemptId}/submit (manual OR auto at 00:00)
    C->>SVC: submitAttempt() [SELECT ... FOR UPDATE]
    SVC->>DB: Grade & UPDATE status='SUBMITTED' WHERE status='IN_PROGRESS'
    C-->>S: Redirect /student/attempts/{attemptId}/result
```

---

## 4. Application Pages Overview

### Public / Auth
- **Home (`/`)**: Overview and navigation links to Student Login, Admin Login, and Student Registration.
- **Student Login (`/login`)** & **Registration (`/register`)**: Clean auth forms with validation and flash messages.
- **Admin Login (`/admin/login`)**: Separate login endpoint enforcing `ADMIN` role.

### Admin Pages
- **Admin Dashboard (`/admin/dashboard`)**: Summary cards, quiz management table, delete confirmations, recent attempts.
- **Create / Edit Quiz (`/admin/quizzes/new`, `/admin/quizzes/{id}/edit`)**: Title, description, duration, total marks, pass %.
- **Manage Quiz (`/admin/quizzes/{id}`)**: Question list with highlighted correct options, Publish/Close/Delete controls.
- **Add Question (`/admin/quizzes/{id}/questions/new`)**: Question text, marks, exactly 4 options (A–D), radio button for single correct answer, "Save & Add Another".
- **Manage Students (`/admin/students`)**: Table of registered students linking to individual result histories.
- **Quiz-Wise Results (`/admin/quizzes/{id}/results`)**: Unique students attempted, submitted/total attempts, avg/highest %, passed count, attempt rows.

### Student Pages
- **Student Dashboard (`/student/dashboard`)**: Published quiz cards and recent attempts.
- **Quiz Instructions (`/student/quizzes/{id}/instructions`)**: Summary stats, exam rules, Start Quiz button.
- **Attend Quiz (`/student/attempts/{id}`)**: Sticky countdown timer, auto-save status, question cards, Previous/Next controls, question navigator palette.
- **Quiz Result (`/student/attempts/{id}/result`)**: Score, percentage, PASS/FAIL banner, question-by-question answer review.
- **Quiz History (`/student/history`)**: All past attempts with resume (if in progress) or view result links.
