-- ============================================================================
-- Online Quiz Management System - MySQL Schema Script
-- Database: online_quiz_db
-- Compatible with MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS online_quiz_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE online_quiz_db;

-- ----------------------------------------------------------------------------
-- 1. users: Stores both ADMIN and STUDENT accounts
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    user_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100)            NOT NULL,
    email      VARCHAR(150)            NOT NULL,
    password   VARCHAR(255)            NOT NULL COMMENT 'BCrypt hashed password',
    role       ENUM('ADMIN','STUDENT') NOT NULL DEFAULT 'STUDENT',
    created_at TIMESTAMP               NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. quizzes: Quiz metadata configured by Admin
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quizzes (
    quiz_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(200)                           NOT NULL,
    description      TEXT,
    duration_minutes INT                                    NOT NULL,
    total_marks      DECIMAL(6,2)                           NOT NULL,
    pass_percentage  DECIMAL(5,2)                           NOT NULL,
    status           ENUM('DRAFT','PUBLISHED','CLOSED')     NOT NULL DEFAULT 'DRAFT',
    created_by       BIGINT                                 NOT NULL,
    created_at       TIMESTAMP                              NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_quizzes_created_by FOREIGN KEY (created_by)
        REFERENCES users (user_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_quizzes_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_quizzes_total_marks CHECK (total_marks > 0),
    CONSTRAINT chk_quizzes_pass_pct CHECK (pass_percentage >= 0 AND pass_percentage <= 100),
    INDEX idx_quizzes_status (status),
    INDEX idx_quizzes_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. questions: Multiple-choice questions belonging to a quiz
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS questions (
    question_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id       BIGINT       NOT NULL,
    question_text TEXT         NOT NULL,
    marks         DECIMAL(6,2) NOT NULL DEFAULT 1.00,
    CONSTRAINT fk_questions_quiz FOREIGN KEY (quiz_id)
        REFERENCES quizzes (quiz_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_questions_marks CHECK (marks > 0),
    INDEX idx_questions_quiz (quiz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. question_options: Exactly 4 options per question (enforced by Service)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS question_options (
    option_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT       NOT NULL,
    option_text VARCHAR(500) NOT NULL,
    is_correct  TINYINT(1)   NOT NULL DEFAULT 0,
    CONSTRAINT fk_options_question FOREIGN KEY (question_id)
        REFERENCES questions (question_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_options_is_correct CHECK (is_correct IN (0, 1)),
    INDEX idx_options_question (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. quiz_attempts: Tracks each student attempt and server-side timer window
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS quiz_attempts (
    attempt_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    quiz_id      BIGINT                             NOT NULL,
    student_id   BIGINT                             NOT NULL,
    started_at   DATETIME                           NOT NULL COMMENT 'UTC timestamp set by server',
    expires_at   DATETIME                           NOT NULL COMMENT 'UTC expiry = started_at + duration_minutes',
    submitted_at DATETIME                           NULL     COMMENT 'UTC submission timestamp',
    score        DECIMAL(6,2)                       NULL,
    percentage   DECIMAL(5,2)                       NULL,
    status       ENUM('IN_PROGRESS','SUBMITTED')    NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_attempts_quiz FOREIGN KEY (quiz_id)
        REFERENCES quizzes (quiz_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_attempts_student FOREIGN KEY (student_id)
        REFERENCES users (user_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX idx_attempts_student_quiz (student_id, quiz_id),
    INDEX idx_attempts_quiz_status (quiz_id, status),
    INDEX idx_attempts_status_expires (status, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. student_answers: Student's selected option per question in an attempt
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_answers (
    answer_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id         BIGINT NOT NULL,
    question_id        BIGINT NOT NULL,
    selected_option_id BIGINT NOT NULL,
    CONSTRAINT uk_answers_attempt_question UNIQUE (attempt_id, question_id),
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id)
        REFERENCES quiz_attempts (attempt_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id)
        REFERENCES questions (question_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_answers_option FOREIGN KEY (selected_option_id)
        REFERENCES question_options (option_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    INDEX idx_answers_attempt (attempt_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Initial Admin Account Setup (DO NOT hardcode real passwords in source code!)
-- Option A (Recommended): Set environment variables before starting Tomcat:
--   QUIZ_ADMIN_NAME=System Admin
--   QUIZ_ADMIN_EMAIL=admin@example.com
--   QUIZ_ADMIN_PASSWORD=<strong-password>
-- AdminAccountBootstrap creates the account securely with BCrypt on startup.
--
-- Option B: Generate a BCrypt hash using com.quiz.service.PasswordUtil main():
--   INSERT INTO users (name, email, password, role)
--   VALUES ('System Admin', 'admin@example.com', '<BCRYPT_HASH>', 'ADMIN');
-- ============================================================================
