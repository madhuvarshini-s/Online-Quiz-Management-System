package com.quiz.model;

import java.math.BigDecimal;

/**
 * Aggregated result metrics for a single quiz shown on the Admin Quiz Results view.
 */
public class QuizStats {

    private int totalAttempts;
    private int submittedAttempts;
    private int uniqueStudentsAttempted;
    private int passedCount;
    private BigDecimal averagePercentage = BigDecimal.ZERO;
    private BigDecimal highestPercentage = BigDecimal.ZERO;

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public int getSubmittedAttempts() {
        return submittedAttempts;
    }

    public void setSubmittedAttempts(int submittedAttempts) {
        this.submittedAttempts = submittedAttempts;
    }

    public int getUniqueStudentsAttempted() {
        return uniqueStudentsAttempted;
    }

    public void setUniqueStudentsAttempted(int uniqueStudentsAttempted) {
        this.uniqueStudentsAttempted = uniqueStudentsAttempted;
    }

    public int getPassedCount() {
        return passedCount;
    }

    public void setPassedCount(int passedCount) {
        this.passedCount = passedCount;
    }

    public BigDecimal getAveragePercentage() {
        return averagePercentage;
    }

    public void setAveragePercentage(BigDecimal averagePercentage) {
        this.averagePercentage = averagePercentage != null ? averagePercentage : BigDecimal.ZERO;
    }

    public BigDecimal getHighestPercentage() {
        return highestPercentage;
    }

    public void setHighestPercentage(BigDecimal highestPercentage) {
        this.highestPercentage = highestPercentage != null ? highestPercentage : BigDecimal.ZERO;
    }
}
