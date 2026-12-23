package com.quiz.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.quiz.dao.QuestionDao;
import com.quiz.dao.QuizAttemptDao;
import com.quiz.dao.QuizDao;
import com.quiz.dao.StudentAnswerDao;
import com.quiz.exception.ForbiddenException;
import com.quiz.exception.ResourceNotFoundException;
import com.quiz.exception.ValidationException;
import com.quiz.model.AnswerReviewItem;
import com.quiz.model.AttemptStatus;
import com.quiz.model.AttemptSummary;
import com.quiz.model.Quiz;
import com.quiz.model.QuizAttempt;
import com.quiz.model.QuizStatus;

/**
 * Core exam lifecycle service:
 * - Server-side start/expiry timestamps (never trusts browser clock)
 * - Answer auto-saving with ownership, option-membership, and expiry checks
 * - Atomic transactional grading with duplicate-submission prevention
 */
@Service
public class AttemptService {

    private final QuizDao quizDao;
    private final QuestionDao questionDao;
    private final QuizAttemptDao attemptDao;
    private final StudentAnswerDao answerDao;

    public AttemptService(QuizDao quizDao, QuestionDao questionDao,
                          QuizAttemptDao attemptDao, StudentAnswerDao answerDao) {
        this.quizDao = quizDao;
        this.questionDao = questionDao;
        this.attemptDao = attemptDao;
        this.answerDao = answerDao;
    }

    /**
     * Starts a new quiz attempt or resumes an unexpired IN_PROGRESS attempt.
     * Multiple attempts are allowed after previous attempts are submitted.
     */
    @Transactional
    public QuizAttempt startOrResumeAttempt(Long quizId, Long studentId) {
        Quiz quiz = quizDao.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));

        if (quiz.getStatus() != QuizStatus.PUBLISHED) {
            throw new ValidationException("This quiz is not currently open for attempts.");
        }
        if (quiz.getQuestionCount() <= 0) {
            throw new ValidationException("This quiz has no questions yet.");
        }

        Optional<QuizAttempt> existingOpt = attemptDao.findLatestInProgress(quizId, studentId);
        Instant now = Instant.now();
        if (existingOpt.isPresent()) {
            QuizAttempt existing = existingOpt.get();
            if (now.isBefore(existing.getExpiresAt())) {
                return existing;
            }
            // Previous attempt expired while away; finalize it before starting a fresh one
            finalizeAttemptLocked(existing.getAttemptId(), studentId, true);
        }

        Instant expiresAt = now.plus(Duration.ofMinutes(quiz.getDurationMinutes()));
        Long attemptId = attemptDao.create(quizId, studentId, now, expiresAt);
        return attemptDao.findById(attemptId)
                .orElseThrow(() -> new IllegalStateException("Failed to load newly created attempt."));
    }

    /**
     * Loads an attempt for the student exam page. Auto-submits if the server expiry time passed.
     */
    @Transactional
    public QuizAttempt getAttemptForExam(Long attemptId, Long studentId) {
        QuizAttempt attempt = attemptDao.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        verifyOwnership(attempt, studentId);

        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS
                && !Instant.now().isBefore(attempt.getExpiresAt())) {
            return finalizeAttemptLocked(attemptId, studentId, true);
        }
        return attempt;
    }

    /**
     * Saves or updates a student's selected option after strict server-side validation.
     */
    @Transactional
    public SaveAnswerResult saveAnswer(Long attemptId, Long studentId, Long questionId, Long optionId) {
        QuizAttempt attempt = attemptDao.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        verifyOwnership(attempt, studentId);

        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            return new SaveAnswerResult(false, true, 0L, "This quiz has already been submitted.");
        }

        Instant now = Instant.now();
        if (!now.isBefore(attempt.getExpiresAt())) {
            finalizeAttemptWithinLock(attempt, now, true);
            return new SaveAnswerResult(false, true, 0L, "Time has expired. Your quiz was automatically submitted.");
        }

        if (questionId == null || optionId == null) {
            throw new ValidationException("Question and option are required.");
        }
        if (!questionDao.questionBelongsToQuiz(questionId, attempt.getQuizId())) {
            throw new ValidationException("Selected question does not belong to this quiz.");
        }
        if (!questionDao.optionBelongsToQuestion(optionId, questionId)) {
            throw new ValidationException("Selected option does not belong to the specified question.");
        }

        answerDao.upsertAnswer(attemptId, questionId, optionId);
        long remaining = calculateRemainingSeconds(attempt, now);
        return new SaveAnswerResult(true, false, remaining, "Answer saved");
    }

    /**
     * Submits a quiz attempt atomically (idempotent to prevent duplicate submissions).
     */
    @Transactional
    public QuizAttempt submitAttempt(Long attemptId, Long studentId, boolean autoSubmitted) {
        return finalizeAttemptLocked(attemptId, studentId, autoSubmitted);
    }

    /**
     * Returns saved questionId -> selectedOptionId map for restoring selections after page refresh.
     */
    public Map<Long, Long> getSavedAnswers(Long attemptId, Long studentId) {
        QuizAttempt attempt = attemptDao.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        verifyOwnership(attempt, studentId);
        return answerDao.findAnswerMapByAttemptId(attemptId);
    }

    /**
     * Loads a student's own result summary. Ensures expired IN_PROGRESS attempts are finalized first.
     */
    @Transactional
    public AttemptSummary getResultForStudent(Long attemptId, Long studentId) {
        QuizAttempt attempt = attemptDao.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        verifyOwnership(attempt, studentId);

        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS) {
            if (!Instant.now().isBefore(attempt.getExpiresAt())) {
                finalizeAttemptLocked(attemptId, studentId, true);
            } else {
                throw new ValidationException("This quiz is still in progress. Submit it to view your result.");
            }
        }
        return attemptDao.findSummaryById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found."));
    }

    @Transactional
    public AttemptSummary getResultForAdmin(Long attemptId) {
        QuizAttempt attempt = attemptDao.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        if (attempt.getStatus() == AttemptStatus.IN_PROGRESS
                && !Instant.now().isBefore(attempt.getExpiresAt())) {
            finalizeAttemptLocked(attemptId, attempt.getStudentId(), true);
        }
        return attemptDao.findSummaryById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found."));
    }

    public List<AnswerReviewItem> getAnswerReview(Long attemptId, Long quizId) {
        return answerDao.findReviewByAttempt(attemptId, quizId);
    }

    @Transactional
    public List<AttemptSummary> getStudentHistory(Long studentId) {
        List<AttemptSummary> summaries = attemptDao.findSummariesByStudent(studentId);
        finalizeExpiredSummaries(summaries);
        return attemptDao.findSummariesByStudent(studentId);
    }

    @Transactional
    public List<AttemptSummary> getQuizResultsForAdmin(Long quizId) {
        List<AttemptSummary> summaries = attemptDao.findSummariesByQuiz(quizId);
        finalizeExpiredSummaries(summaries);
        return attemptDao.findSummariesByQuiz(quizId);
    }

    public List<AttemptSummary> getRecentAttempts(int limit) {
        return attemptDao.findRecentSummaries(limit);
    }

    public int countAllAttempts() {
        return attemptDao.countAll();
    }

    public int countSubmittedByStudent(Long studentId) {
        return attemptDao.countSubmittedByStudent(studentId);
    }

    public long calculateRemainingSeconds(QuizAttempt attempt) {
        return calculateRemainingSeconds(attempt, Instant.now());
    }

    private long calculateRemainingSeconds(QuizAttempt attempt, Instant now) {
        long seconds = Duration.between(now, attempt.getExpiresAt()).getSeconds();
        return Math.max(0L, seconds);
    }

    private void finalizeExpiredSummaries(List<AttemptSummary> summaries) {
        Instant now = Instant.now();
        for (AttemptSummary s : summaries) {
            if (s.getStatus() == AttemptStatus.IN_PROGRESS
                    && s.getExpiresAt() != null
                    && !now.isBefore(s.getExpiresAt())) {
                finalizeAttemptLocked(s.getAttemptId(), s.getStudentId(), true);
            }
        }
    }

    private QuizAttempt finalizeAttemptLocked(Long attemptId, Long studentId, boolean autoSubmitted) {
        QuizAttempt attempt = attemptDao.findByIdForUpdate(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found."));
        verifyOwnership(attempt, studentId);

        if (attempt.getStatus() == AttemptStatus.SUBMITTED) {
            // Idempotent: already submitted, do not re-grade or overwrite submitted_at
            return attempt;
        }
        return finalizeAttemptWithinLock(attempt, Instant.now(), autoSubmitted);
    }

    private QuizAttempt finalizeAttemptWithinLock(QuizAttempt attempt, Instant now, boolean autoSubmitted) {
        Quiz quiz = quizDao.findById(attempt.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));

        BigDecimal score = answerDao.calculateScore(attempt.getAttemptId());
        BigDecimal maxMarks = questionDao.sumMarksByQuizId(attempt.getQuizId());
        if (maxMarks.compareTo(BigDecimal.ZERO) <= 0) {
            maxMarks = quiz.getTotalMarks();
        }

        BigDecimal percentage = maxMarks.compareTo(BigDecimal.ZERO) > 0
                ? score.multiply(new BigDecimal("100")).divide(maxMarks, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Instant effectiveSubmittedAt = (autoSubmitted || now.isAfter(attempt.getExpiresAt()))
                ? attempt.getExpiresAt()
                : now;

        attemptDao.markSubmitted(attempt.getAttemptId(), effectiveSubmittedAt, score, percentage);

        return attemptDao.findById(attempt.getAttemptId())
                .orElseThrow(() -> new IllegalStateException("Attempt missing after submission."));
    }

    private void verifyOwnership(QuizAttempt attempt, Long studentId) {
        if (!attempt.getStudentId().equals(studentId)) {
            throw new ForbiddenException("You do not have permission to access another student's quiz attempt.");
        }
    }

    public record SaveAnswerResult(boolean saved, boolean expired, long remainingSeconds, String message) {
    }
}
