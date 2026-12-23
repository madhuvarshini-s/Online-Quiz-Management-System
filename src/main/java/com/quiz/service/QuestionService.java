package com.quiz.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quiz.dao.QuestionDao;
import com.quiz.dao.QuizDao;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.exception.ValidationException;
import com.quiz.model.Question;
import com.quiz.model.QuestionOption;

@Service
public class QuestionService {

    private final QuestionDao questionDao;
    private final QuizDao quizDao;

    public QuestionService(QuestionDao questionDao, QuizDao quizDao) {
        this.questionDao = questionDao;
        this.quizDao = quizDao;
    }

    /**
     * Atomically creates a question with EXACTLY 4 options and EXACTLY 1 correct answer.
     */
    @Transactional
    public Long addQuestion(Long quizId, String questionText, BigDecimal marks,
                            List<String> optionTexts, int correctIndex) {
        quizDao.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));

        String cleanText = questionText != null ? questionText.trim() : "";
        if (cleanText.length() < 3) {
            throw new ValidationException("Question text must be at least 3 characters long.");
        }
        if (marks == null || marks.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Question marks must be greater than zero.");
        }
        if (optionTexts == null || optionTexts.size() != 4) {
            throw new ValidationException("Each question must have exactly 4 options.");
        }
        for (int i = 0; i < 4; i++) {
            String opt = optionTexts.get(i);
            if (opt == null || opt.trim().isEmpty()) {
                throw new ValidationException("Option " + (char) ('A' + i) + " cannot be empty.");
            }
            if (opt.trim().length() > 500) {
                throw new ValidationException("Option " + (char) ('A' + i) + " cannot exceed 500 characters.");
            }
        }
        if (correctIndex < 0 || correctIndex > 3) {
            throw new ValidationException("You must select exactly one correct option (A, B, C, or D).");
        }

        Question question = new Question();
        question.setQuizId(quizId);
        question.setQuestionText(cleanText);
        question.setMarks(marks);
        Long questionId = questionDao.createQuestion(question);

        for (int i = 0; i < 4; i++) {
            QuestionOption option = new QuestionOption();
            option.setQuestionId(questionId);
            option.setOptionText(optionTexts.get(i).trim());
            option.setCorrect(i == correctIndex);
            questionDao.createOption(option);
        }

        return questionId;
    }

    @Transactional
    public void deleteQuestion(Long quizId, Long questionId) {
        int deleted = questionDao.deleteQuestion(questionId, quizId);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Question not found for this quiz.");
        }
    }

    public List<Question> getQuestionsForAdmin(Long quizId) {
        return questionDao.findByQuizIdForAdmin(quizId);
    }

    public List<Question> getQuestionsForStudent(Long quizId) {
        return questionDao.findByQuizIdForStudent(quizId);
    }
}
