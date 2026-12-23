package com.quiz.dao;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.quiz.model.AnswerReviewItem;

@Repository
public class StudentAnswerDao {

    private final JdbcTemplate jdbcTemplate;

    public StudentAnswerDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Inserts or updates a student's selected option for a given attempt and question.
     */
    public void upsertAnswer(Long attemptId, Long questionId, Long selectedOptionId) {
        String sql = "INSERT INTO student_answers (attempt_id, question_id, selected_option_id) "
                   + "VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE selected_option_id = VALUES(selected_option_id)";
        jdbcTemplate.update(sql, attemptId, questionId, selectedOptionId);
    }

    /**
     * Returns map of questionId -> selectedOptionId for restoring saved answers on refresh.
     */
    public Map<Long, Long> findAnswerMapByAttemptId(Long attemptId) {
        String sql = "SELECT question_id, selected_option_id FROM student_answers WHERE attempt_id = ?";
        Map<Long, Long> result = new LinkedHashMap<>();
        jdbcTemplate.query(sql, rs -> {
            result.put(rs.getLong("question_id"), rs.getLong("selected_option_id"));
        }, attemptId);
        return result;
    }

    /**
     * Calculates total marks earned for correctly answered questions in an attempt.
     */
    public BigDecimal calculateScore(Long attemptId) {
        String sql = "SELECT COALESCE(SUM(q.marks), 0) "
                   + "FROM student_answers sa "
                   + "JOIN questions q ON sa.question_id = q.question_id "
                   + "JOIN question_options o ON sa.selected_option_id = o.option_id "
                   + "WHERE sa.attempt_id = ? "
                   + "  AND o.question_id = sa.question_id "
                   + "  AND o.is_correct = 1";
        BigDecimal score = jdbcTemplate.queryForObject(sql, BigDecimal.class, attemptId);
        return score != null ? score : BigDecimal.ZERO;
    }

    /**
     * Builds per-question review details (ONLY called after attempt is SUBMITTED).
     */
    public List<AnswerReviewItem> findReviewByAttempt(Long attemptId, Long quizId) {
        String sql = "SELECT q.question_id, q.question_text, q.marks, "
                   + "so.option_text AS selected_text, "
                   + "so.is_correct AS selected_correct, "
                   + "co.option_text AS correct_text "
                   + "FROM questions q "
                   + "LEFT JOIN student_answers sa ON sa.question_id = q.question_id AND sa.attempt_id = ? "
                   + "LEFT JOIN question_options so ON sa.selected_option_id = so.option_id "
                   + "LEFT JOIN question_options co ON co.question_id = q.question_id AND co.is_correct = 1 "
                   + "WHERE q.quiz_id = ? "
                   + "ORDER BY q.question_id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AnswerReviewItem item = new AnswerReviewItem();
            item.setQuestionId(rs.getLong("question_id"));
            item.setQuestionText(rs.getString("question_text"));
            item.setMarks(rs.getBigDecimal("marks"));
            String selectedText = rs.getString("selected_text");
            item.setAnswered(selectedText != null);
            item.setSelectedOptionText(selectedText);
            item.setCorrectOptionText(rs.getString("correct_text"));
            item.setCorrect(selectedText != null && rs.getInt("selected_correct") == 1);
            return item;
        }, attemptId, quizId);
    }
}
