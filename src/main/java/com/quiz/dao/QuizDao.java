package com.quiz.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.quiz.model.Quiz;
import com.quiz.model.QuizStatus;

@Repository
public class QuizDao {

    private final JdbcTemplate jdbcTemplate;

    private static final String QUIZ_WITH_COUNTS_SELECT =
            "SELECT q.quiz_id, q.title, q.description, q.duration_minutes, q.total_marks, "
            + "q.pass_percentage, q.status, q.created_by, q.created_at, "
            + "(SELECT COUNT(*) FROM questions qs WHERE qs.quiz_id = q.quiz_id) AS question_count, "
            + "(SELECT COALESCE(SUM(qs.marks), 0) FROM questions qs WHERE qs.quiz_id = q.quiz_id) AS sum_marks, "
            + "(SELECT COUNT(DISTINCT qa.student_id) FROM quiz_attempts qa WHERE qa.quiz_id = q.quiz_id) AS attempt_count "
            + "FROM quizzes q ";

    private static final RowMapper<Quiz> QUIZ_MAPPER = (rs, rowNum) -> {
        Quiz quiz = new Quiz();
        quiz.setQuizId(rs.getLong("quiz_id"));
        quiz.setTitle(rs.getString("title"));
        quiz.setDescription(rs.getString("description"));
        quiz.setDurationMinutes(rs.getInt("duration_minutes"));
        quiz.setTotalMarks(rs.getBigDecimal("total_marks"));
        quiz.setPassPercentage(rs.getBigDecimal("pass_percentage"));
        quiz.setStatus(QuizStatus.valueOf(rs.getString("status")));
        quiz.setCreatedBy(rs.getLong("created_by"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        quiz.setCreatedAt(createdAt != null ? createdAt.toInstant() : null);
        quiz.setQuestionCount(rs.getInt("question_count"));
        BigDecimal sumMarks = rs.getBigDecimal("sum_marks");
        quiz.setSumQuestionMarks(sumMarks != null ? sumMarks : BigDecimal.ZERO);
        quiz.setAttemptCount(rs.getInt("attempt_count"));
        return quiz;
    };

    public QuizDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long create(Quiz quiz) {
        String sql = "INSERT INTO quizzes (title, description, duration_minutes, total_marks, pass_percentage, status, created_by) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, quiz.getTitle());
            ps.setString(2, quiz.getDescription());
            ps.setInt(3, quiz.getDurationMinutes());
            ps.setBigDecimal(4, quiz.getTotalMarks());
            ps.setBigDecimal(5, quiz.getPassPercentage());
            ps.setString(6, quiz.getStatus().name());
            ps.setLong(7, quiz.getCreatedBy());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    public int update(Quiz quiz) {
        String sql = "UPDATE quizzes SET title = ?, description = ?, duration_minutes = ?, "
                   + "total_marks = ?, pass_percentage = ? WHERE quiz_id = ?";
        return jdbcTemplate.update(sql,
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getDurationMinutes(),
                quiz.getTotalMarks(),
                quiz.getPassPercentage(),
                quiz.getQuizId());
    }

    public int updateStatus(Long quizId, QuizStatus status) {
        return jdbcTemplate.update(
                "UPDATE quizzes SET status = ? WHERE quiz_id = ?",
                status.name(), quizId);
    }

    public int deleteById(Long quizId) {
        return jdbcTemplate.update("DELETE FROM quizzes WHERE quiz_id = ?", quizId);
    }

    public Optional<Quiz> findById(Long quizId) {
        String sql = QUIZ_WITH_COUNTS_SELECT + "WHERE q.quiz_id = ?";
        List<Quiz> list = jdbcTemplate.query(sql, QUIZ_MAPPER, quizId);
        return list.stream().findFirst();
    }

    public List<Quiz> findAll() {
        return jdbcTemplate.query(QUIZ_WITH_COUNTS_SELECT + "ORDER BY q.created_at DESC", QUIZ_MAPPER);
    }

    public List<Quiz> findPublished() {
        return jdbcTemplate.query(
                QUIZ_WITH_COUNTS_SELECT + "WHERE q.status = 'PUBLISHED' ORDER BY q.created_at DESC",
                QUIZ_MAPPER);
    }

    public int countAll() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM quizzes", Integer.class);
        return count != null ? count : 0;
    }

    public int countByStatus(QuizStatus status) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM quizzes WHERE status = ?", Integer.class, status.name());
        return count != null ? count : 0;
    }
}
