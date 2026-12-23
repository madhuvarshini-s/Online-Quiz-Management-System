package com.quiz.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quiz.dao.QuestionDao;
import com.quiz.dao.QuizAttemptDao;
import com.quiz.dao.QuizDao;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.exception.ValidationException;
import com.quiz.model.Question;
import com.quiz.model.QuestionOption;
import com.quiz.model.Quiz;
import com.quiz.model.QuizStats;
import com.quiz.model.QuizStatus;

@Service
public class QuizService {

    private final QuizDao quizDao;
    private final QuestionDao questionDao;
    private final QuizAttemptDao attemptDao;

    public QuizService(QuizDao quizDao, QuestionDao questionDao, QuizAttemptDao attemptDao) {
        this.quizDao = quizDao;
        this.questionDao = questionDao;
        this.attemptDao = attemptDao;
    }

    @Transactional
    public Long createQuiz(String title, String description, int durationMinutes,
                           BigDecimal totalMarks, BigDecimal passPercentage, Long createdBy) {
        validateQuizFields(title, durationMinutes, totalMarks, passPercentage);

        Quiz quiz = new Quiz();
        quiz.setTitle(title.trim());
        quiz.setDescription(description != null ? description.trim() : "");
        quiz.setDurationMinutes(durationMinutes);
        quiz.setTotalMarks(totalMarks);
        quiz.setPassPercentage(passPercentage);
        quiz.setStatus(QuizStatus.DRAFT);
        quiz.setCreatedBy(createdBy);

        return quizDao.create(quiz);
    }

    @Transactional
    public void updateQuiz(Long quizId, String title, String description, int durationMinutes,
                           BigDecimal totalMarks, BigDecimal passPercentage) {
        getQuizById(quizId);
        validateQuizFields(title, durationMinutes, totalMarks, passPercentage);

        Quiz quiz = new Quiz();
        quiz.setQuizId(quizId);
        quiz.setTitle(title.trim());
        quiz.setDescription(description != null ? description.trim() : "");
        quiz.setDurationMinutes(durationMinutes);
        quiz.setTotalMarks(totalMarks);
        quiz.setPassPercentage(passPercentage);

        quizDao.update(quiz);
    }

    @Transactional
    public void publishQuiz(Long quizId) {
        getQuizById(quizId);
        List<Question> questions = questionDao.findByQuizIdForAdmin(quizId);
        if (questions.isEmpty()) {
            throw new ValidationException("Cannot publish a quiz without any questions. Please add at least one question first.");
        }
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            List<QuestionOption> opts = q.getOptions();
            if (opts.size() != 4) {
                throw new ValidationException("Question #" + (i + 1) + " must have exactly 4 options before publishing.");
            }
            long correctCount = opts.stream().filter(QuestionOption::isCorrect).count();
            if (correctCount != 1) {
                throw new ValidationException("Question #" + (i + 1) + " must have exactly 1 correct answer before publishing.");
            }
        }
        quizDao.updateStatus(quizId, QuizStatus.PUBLISHED);
    }

    @Transactional
    public void closeQuiz(Long quizId) {
        getQuizById(quizId);
        quizDao.updateStatus(quizId, QuizStatus.CLOSED);
    }

    @Transactional
    public void deleteQuiz(Long quizId) {
        int deleted = quizDao.deleteById(quizId);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Quiz not found.");
        }
    }

    public Quiz getQuizById(Long quizId) {
        return quizDao.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
    }

    public List<Quiz> getAllQuizzes() {
        return quizDao.findAll();
    }

    public List<Quiz> getPublishedQuizzes() {
        return quizDao.findPublished();
    }

    public QuizStats getQuizStats(Quiz quiz) {
        return attemptDao.findStatsByQuiz(quiz.getQuizId(), quiz.getPassPercentage());
    }

    public int countAllQuizzes() {
        return quizDao.countAll();
    }

    public int countPublishedQuizzes() {
        return quizDao.countByStatus(QuizStatus.PUBLISHED);
    }

    private void validateQuizFields(String title, int durationMinutes,
                                    BigDecimal totalMarks, BigDecimal passPercentage) {
        String cleanTitle = title != null ? title.trim() : "";
        if (cleanTitle.length() < 3 || cleanTitle.length() > 200) {
            throw new ValidationException("Quiz title must be between 3 and 200 characters.");
        }
        if (durationMinutes < 1 || durationMinutes > 600) {
            throw new ValidationException("Duration must be between 1 and 600 minutes.");
        }
        if (totalMarks == null || totalMarks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Total marks must be greater than zero.");
        }
        if (passPercentage == null
                || passPercentage.compareTo(BigDecimal.ZERO) < 0
                || passPercentage.compareTo(new BigDecimal("100")) > 0) {
            throw new ValidationException("Pass percentage must be between 0 and 100.");
        }
    }
}
