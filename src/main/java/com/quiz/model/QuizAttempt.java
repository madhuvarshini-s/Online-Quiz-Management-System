package com.quiz.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class QuizAttempt {

    private static final DateTimeFormatter DISPLAY_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a").withZone(ZoneId.systemDefault());

    private Long attemptId;
    private Long quizId;
    private Long studentId;
    private Instant startedAt;
    private Instant expiresAt;
    private Instant submittedAt;
    private BigDecimal score;
    private BigDecimal percentage;
    private AttemptStatus status;

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public AttemptStatus getStatus() {
        return status;
    }

    public void setStatus(AttemptStatus status) {
        this.status = status;
    }

    public String getStartedAtFormatted() {
        return startedAt != null ? DISPLAY_FMT.format(startedAt) : "-";
    }

    public String getExpiresAtFormatted() {
        return expiresAt != null ? DISPLAY_FMT.format(expiresAt) : "-";
    }

    public String getSubmittedAtFormatted() {
        return submittedAt != null ? DISPLAY_FMT.format(submittedAt) : "-";
    }

    public boolean isSubmitted() {
        return status == AttemptStatus.SUBMITTED;
    }
}
