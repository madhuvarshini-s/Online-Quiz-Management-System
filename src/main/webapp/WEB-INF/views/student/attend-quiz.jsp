<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${quiz.title}" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div id="exam-config"
     data-save-url="${pageContext.request.contextPath}/student/attempts/${attempt.attemptId}/answer"
     data-time-url="${pageContext.request.contextPath}/student/attempts/${attempt.attemptId}/time"
     data-csrf="<c:out value='${csrfToken}' />"
     data-remaining-seconds="<c:out value='${remainingSeconds}' />"></div>

<header class="exam-header">
    <div>
        <h1 class="exam-title"><c:out value="${quiz.title}" /></h1>
        <div class="save-status" id="save-status">Answers auto-save when selected</div>
    </div>

    <div class="action-group">
        <div class="timer-box timer-ok" id="timer-box" aria-live="polite">
            <span>Time Left:</span>
            <span id="countdown-timer">--:--</span>
        </div>

        <form id="submit-quiz-form" method="post"
              action="${pageContext.request.contextPath}/student/attempts/${attempt.attemptId}/submit"
              class="inline-form">
            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
            <input type="hidden" name="autoSubmitted" id="auto-submitted-input" value="false">
            <button type="submit" id="manual-submit-btn" class="btn btn-success">Submit Quiz</button>
        </form>
    </div>
</header>

<div class="exam-layout">
    <div>
        <c:forEach var="q" items="${questions}" varStatus="status">
            <c:set var="savedOptId" value="${savedAnswers[q.questionId]}" />
            <div class="exam-question-card ${status.index == 0 ? '' : 'hidden'}"
                 data-question-id="<c:out value='${q.questionId}' />">

                <div class="exam-q-meta">
                    <span>Question <c:out value="${status.index + 1}" /> of <c:out value="${questions.size()}" /></span>
                    <span class="badge badge-info"><c:out value="${q.marks}" /> mark(s)</span>
                </div>

                <h2 class="exam-q-text"><c:out value="${q.questionText}" /></h2>

                <div>
                    <c:forEach var="opt" items="${q.options}">
                        <c:set var="isSelected" value="${savedOptId == opt.optionId}" />
                        <label class="exam-option ${isSelected ? 'selected' : ''}">
                            <input type="radio"
                                   name="question_${q.questionId}"
                                   value="<c:out value='${opt.optionId}' />"
                                   data-question-id="<c:out value='${q.questionId}' />"
                                   ${isSelected ? 'checked' : ''}>
                            <span><c:out value="${opt.optionText}" /></span>
                        </label>
                    </c:forEach>
                </div>

                <div class="exam-nav-row">
                    <span class="form-hint">Select one option. Changes save automatically.</span>
                </div>
            </div>
        </c:forEach>

        <div class="action-group" style="justify-content: space-between; margin-top: 16px;">
            <button type="button" id="prev-question-btn" class="btn btn-secondary">&larr; Previous</button>
            <button type="button" id="next-question-btn" class="btn btn-primary">Next &rarr;</button>
        </div>
    </div>

    <aside class="palette-card">
        <h3>Question Navigator</h3>
        <div class="form-hint" style="margin-bottom: 12px;">
            Answered: <strong id="answered-count">0</strong> / <c:out value="${questions.size()}" />
        </div>
        <div class="palette-grid">
            <c:forEach var="q" items="${questions}" varStatus="status">
                <c:set var="isAnswered" value="${not empty savedAnswers[q.questionId]}" />
                <button type="button"
                        class="palette-btn ${isAnswered ? 'answered' : ''} ${status.index == 0 ? 'current' : ''}">
                    <c:out value="${status.index + 1}" />
                </button>
            </c:forEach>
        </div>
        <div class="form-hint" style="line-height: 1.7;">
            <div><span class="badge badge-pass">Green</span> Saved</div>
            <div style="margin-top: 4px;">Timer is synced with the server clock every 30s.</div>
        </div>
    </aside>
</div>

<script src="${pageContext.request.contextPath}/assets/js/quiz-timer.js"></script>
<jsp:include page="/WEB-INF/views/common/footer.jsp" />
