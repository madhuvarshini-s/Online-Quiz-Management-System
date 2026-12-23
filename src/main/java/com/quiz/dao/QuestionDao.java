package com.quiz.dao;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.quiz.model.Question;
import com.quiz.model.QuestionOption;

@Repository
public class QuestionDao {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Question> QUESTION_MAPPER = (rs, rowNum) -> {
        Question q = new Question();
        q.setQuestionId(rs.getLong("question_id"));
        q.setQuizId(rs.getLong("quiz_id"));
        q.setQuestionText(rs.getString("question_text"));
        q.setMarks(rs.getBigDecimal("marks"));
        return q;
    };

    private static final RowMapper<QuestionOption> OPTION_ADMIN_MAPPER = (rs, rowNum) -> {
        QuestionOption o = new QuestionOption();
        o.setOptionId(rs.getLong("option_id"));
        o.setQuestionId(rs.getLong("question_id"));
        o.setOptionText(rs.getString("option_text"));
        o.setCorrect(rs.getInt("is_correct") == 1);
        return o;
    };

    /**
     * Intentionally omits is_correct so student views can NEVER receive answer keys before submission.
     */
    private static final RowMapper<QuestionOption> OPTION_STUDENT_MAPPER = (rs, rowNum) -> {
        QuestionOption o = new QuestionOption();
        o.setOptionId(rs.getLong("option_id"));
        o.setQuestionId(rs.getLong("question_id"));
        o.setOptionText(rs.getString("option_text"));
        o.setCorrect(false);
        return o;
    };

    public QuestionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long createQuestion(Question question) {
        String sql = "INSERT INTO questions (quiz_id, question_text, marks) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, question.getQuizId());
            ps.setString(2, question.getQuestionText());
            ps.setBigDecimal(3, question.getMarks());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key != null ? key.longValue() : null;
    }

    public void createOption(QuestionOption option) {
        String sql = "INSERT INTO question_options (question_id, option_text, is_correct) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, option.getQuestionId(), option.getOptionText(), option.isCorrect() ? 1 : 0);
    }

    public int deleteQuestion(Long questionId, Long quizId) {
        return jdbcTemplate.update(
                "DELETE FROM questions WHERE question_id = ? AND quiz_id = ?",
                questionId, quizId);
    }

    public Optional<Question> findById(Long questionId) {
        List<Question> list = jdbcTemplate.query(
                "SELECT question_id, quiz_id, question_text, marks FROM questions WHERE question_id = ?",
                QUESTION_MAPPER, questionId);
        return list.stream().findFirst();
    }

    /**
     * Loads full questions and options INCLUDING is_correct (ADMIN ONLY).
     */
    public List<Question> findByQuizIdForAdmin(Long quizId) {
        List<Question> questions = jdbcTemplate.query(
                "SELECT question_id, quiz_id, question_text, marks FROM questions WHERE quiz_id = ? ORDER BY question_id ASC",
                QUESTION_MAPPER, quizId);
        if (questions.isEmpty()) {
            return questions;
        }
        String optSql = "SELECT o.option_id, o.question_id, o.option_text, o.is_correct "
                      + "FROM question_options o "
                      + "JOIN questions q ON o.question_id = q.question_id "
                      + "WHERE q.quiz_id = ? ORDER BY o.question_id ASC, o.option_id ASC";
        List<QuestionOption> options = jdbcTemplate.query(optSql, OPTION_ADMIN_MAPPER, quizId);
        return attachOptions(questions, options);
    }

    /**
     * Loads questions and options WITHOUT selecting is_correct (safe for STUDENT exam view).
     */
    public List<Question> findByQuizIdForStudent(Long quizId) {
        List<Question> questions = jdbcTemplate.query(
                "SELECT question_id, quiz_id, question_text, marks FROM questions WHERE quiz_id = ? ORDER BY question_id ASC",
                QUESTION_MAPPER, quizId);
        if (questions.isEmpty()) {
            return questions;
        }
        String optSql = "SELECT o.option_id, o.question_id, o.option_text "
                      + "FROM question_options o "
                      + "JOIN questions q ON o.question_id = q.question_id "
                      + "WHERE q.quiz_id = ? ORDER BY o.question_id ASC, o.option_id ASC";
        List<QuestionOption> options = jdbcTemplate.query(optSql, OPTION_STUDENT_MAPPER, quizId);
        return attachOptions(questions, options);
    }

    public boolean questionBelongsToQuiz(Long questionId, Long quizId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM questions WHERE question_id = ? AND quiz_id = ?",
                Integer.class, questionId, quizId);
        return count != null && count > 0;
    }

    public boolean optionBelongsToQuestion(Long optionId, Long questionId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM question_options WHERE option_id = ? AND question_id = ?",
                Integer.class, optionId, questionId);
        return count != null && count > 0;
    }

    public BigDecimal sumMarksByQuizId(Long quizId) {
        BigDecimal total = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(marks), 0) FROM questions WHERE quiz_id = ?",
                BigDecimal.class, quizId);
        return total != null ? total : BigDecimal.ZERO;
    }

    private List<Question> attachOptions(List<Question> questions, List<QuestionOption> options) {
        Map<Long, List<QuestionOption>> byQuestion = new LinkedHashMap<>();
        for (Question q : questions) {
            byQuestion.put(q.getQuestionId(), new ArrayList<>());
        }
        for (QuestionOption o : options) {
            List<QuestionOption> list = byQuestion.get(o.getQuestionId());
            if (list != null) {
                list.add(o);
            }
        }
        for (Question q : questions) {
            q.setOptions(byQuestion.get(q.getQuestionId()));
        }
        return questions;
    }
}
