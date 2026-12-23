package com.quiz.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Calendar;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.quiz.model.AttemptStatus;
import com.quiz.model.AttemptSummary;
import com.quiz.model.QuizAttempt;
import com.quiz.model.QuizStats;

@Repository
public class QuizAttemptDao {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<QuizAttempt> ATTEMPT_MAPPER = (rs, rowNum) -> {
        QuizAttempt a = new QuizAttempt();
        a.setAttemptId(rs.getLong("attempt_id"));
        a.setQuizId(rs.getLong("quiz_id"));
        a.setStudentId(rs.getLong("student_id"));
        a.setStartedAt(getUtcInstant(rs, "started_at"));
        a.setExpiresAt(getUtcInstant(rs, "expires_at"));
        a.setSubmittedAt(getUtcInstant(rs, "submitted_at"));
        a.setScore(rs.getBigDecimal("score"));
        a.setPercentage(rs.getBigDecimal("percentage"));
        a.setStatus(AttemptStatus.valueOf(rs.getString("status")));
        return a;
    };

    private static final String SUMMARY_SELECT =
            "SELECT qa.attempt_id, qa.quiz_id, q.title AS quiz_title, qa.student_id, "
            + "u.name AS student_name, u.email AS student_email, "
            + "qa.started_at, qa.expires_at, qa.submitted_at, qa.score, qa.percentage, "
            + "q.pass_percentage, qa.status, "
            + "COALESCE(NULLIF((SELECT SUM(qs.marks) FROM questions qs WHERE qs.quiz_id = q.quiz_id), 0), q.total_marks) AS max_marks "
            + "FROM quiz_attempts qa "
            + "JOIN quizzes q ON qa.quiz_id = q.quiz_id "
            + "JOIN users u ON qa.student_id = u.user_id ";

    private static final RowMapper<AttemptSummary> SUMMARY_MAPPER = (rs, rowNum) -> {
        AttemptSummary s = new AttemptSummary();
        s.setAttemptId(rs.getLong("attempt_id"));
        s.setQuizId(rs.getLong("quiz_id"));
        s.setQuizTitle(rs.getString("quiz_title"));
        s.setStudentId(rs.getLong("student_id"));
        s.setStudentName(rs.getString("student_name"));
        s.setStudentEmail(rs.getString("student_email"));
        s.setStartedAt(getUtcInstant(rs, "started_at"));
        s.setExpiresAt(getUtcInstant(rs, "expires_at"));
        s.setSubmittedAt(getUtcInstant(rs, "submitted_at"));
        s.setScore(rs.getBigDecimal("score"));
        s.setMaxMarks(rs.getBigDecimal("max_marks"));
        s.setPercentage(rs.getBigDecimal("percentage"));
        s.setPassPercentage(rs.getBigDecimal("pass_percentage"));
        s.setStatus(AttemptStatus.valueOf(rs.getString("status")));
        return s;
    };

    public QuizAttemptDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long create(Long quizId, Long studentId, Instant startedAt, Instant expiresAt) {
        String sql = "INSERT INTO quiz_attempts (quiz_id, student_id, started_at, expires_at, status) "
                   + "VALUES (?, ?, ?, ?, 'IN_PROGRESS')";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, quizId);
            ps.setLong(2, studentId);
            ps.setTimestamp(3, Timestamp.from(startedAt), utcCalendar());
            ps.setTimestamp(4, Timestamp.from(expiresAt), utcCalendar());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    public Optional<QuizAttempt> findById(Long attemptId) {
        String sql = "SELECT attempt_id, quiz_id, student_id, started_at, expires_at, submitted_at, "
                   + "score, percentage, status FROM quiz_attempts WHERE attempt_id = ?";
        List<QuizAttempt> list = jdbcTemplate.query(sql, ATTEMPT_MAPPER, attemptId);
        return list.stream().findFirst();
    }

    /**
     * Acquires a row-level lock (FOR UPDATE) inside a transaction to prevent
     * duplicate submissions or answer saves racing with expiry.
     */
    public Optional<QuizAttempt> findByIdForUpdate(Long attemptId) {
        String sql = "SELECT attempt_id, quiz_id, student_id, started_at, expires_at, submitted_at, "
                   + "score, percentage, status FROM quiz_attempts WHERE attempt_id = ? FOR UPDATE";
        List<QuizAttempt> list = jdbcTemplate.query(sql, ATTEMPT_MAPPER, attemptId);
        return list.stream().findFirst();
    }

    public Optional<QuizAttempt> findLatestInProgress(Long quizId, Long studentId) {
        String sql = "SELECT attempt_id, quiz_id, student_id, started_at, expires_at, submitted_at, "
                   + "score, percentage, status FROM quiz_attempts "
                   + "WHERE quiz_id = ? AND student_id = ? AND status = 'IN_PROGRESS' "
                   + "ORDER BY attempt_id DESC LIMIT 1";
        List<QuizAttempt> list = jdbcTemplate.query(sql, ATTEMPT_MAPPER, quizId, studentId);
        return list.stream().findFirst();
    }

    /**
     * Marks an attempt as SUBMITTED only if it is currently IN_PROGRESS.
     * Returns 1 if transitioned, 0 if it was already submitted.
     */
    public int markSubmitted(Long attemptId, Instant submittedAt, BigDecimal score, BigDecimal percentage) {
        String sql = "UPDATE quiz_attempts "
                   + "SET submitted_at = ?, score = ?, percentage = ?, status = 'SUBMITTED' "
                   + "WHERE attempt_id = ? AND status = 'IN_PROGRESS'";
        return jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setTimestamp(1, Timestamp.from(submittedAt), utcCalendar());
            ps.setBigDecimal(2, score);
            ps.setBigDecimal(3, percentage);
            ps.setLong(4, attemptId);
            return ps;
        });
    }

    public List<AttemptSummary> findSummariesByStudent(Long studentId) {
        return jdbcTemplate.query(
                SUMMARY_SELECT + "WHERE qa.student_id = ? ORDER BY qa.attempt_id DESC",
                SUMMARY_MAPPER, studentId);
    }

    public List<AttemptSummary> findSummariesByQuiz(Long quizId) {
        return jdbcTemplate.query(
                SUMMARY_SELECT + "WHERE qa.quiz_id = ? ORDER BY qa.attempt_id DESC",
                SUMMARY_MAPPER, quizId);
    }

    public Optional<AttemptSummary> findSummaryById(Long attemptId) {
        List<AttemptSummary> list = jdbcTemplate.query(
                SUMMARY_SELECT + "WHERE qa.attempt_id = ?",
                SUMMARY_MAPPER, attemptId);
        return list.stream().findFirst();
    }

    public List<AttemptSummary> findRecentSummaries(int limit) {
        return jdbcTemplate.query(
                SUMMARY_SELECT + "ORDER BY qa.attempt_id DESC LIMIT ?",
                SUMMARY_MAPPER, limit);
    }

    public QuizStats findStatsByQuiz(Long quizId, BigDecimal passPercentage) {
        String sql = "SELECT COUNT(*) AS total_attempts, "
                   + "SUM(CASE WHEN status = 'SUBMITTED' THEN 1 ELSE 0 END) AS submitted_attempts, "
                   + "COUNT(DISTINCT student_id) AS unique_students, "
                   + "SUM(CASE WHEN status = 'SUBMITTED' AND percentage >= ? THEN 1 ELSE 0 END) AS passed_count, "
                   + "COALESCE(ROUND(AVG(CASE WHEN status = 'SUBMITTED' THEN percentage END), 2), 0) AS avg_pct, "
                   + "COALESCE(MAX(CASE WHEN status = 'SUBMITTED' THEN percentage END), 0) AS max_pct "
                   + "FROM quiz_attempts WHERE quiz_id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            QuizStats stats = new QuizStats();
            stats.setTotalAttempts(rs.getInt("total_attempts"));
            stats.setSubmittedAttempts(rs.getInt("submitted_attempts"));
            stats.setUniqueStudentsAttempted(rs.getInt("unique_students"));
            stats.setPassedCount(rs.getInt("passed_count"));
            stats.setAveragePercentage(rs.getBigDecimal("avg_pct"));
            stats.setHighestPercentage(rs.getBigDecimal("max_pct"));
            return stats;
        }, passPercentage, quizId);
    }

    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM quiz_attempts", Integer.class);
        return count != null ? count : 0;
    }

    public int countSubmittedByStudent(Long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM quiz_attempts WHERE student_id = ? AND status = 'SUBMITTED'",
                Integer.class, studentId);
        return count != null ? count : 0;
    }

    private static Instant getUtcInstant(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column, utcCalendar());
        return ts != null ? ts.toInstant() : null;
    }

    private static Calendar utcCalendar() {
        return Calendar.getInstance(UTC);
    }
}
