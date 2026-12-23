<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quiz Instructions" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/student-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title"><c:out value="${quiz.title}" /></h1>
                <p class="page-subtitle">Please read all instructions carefully before starting.</p>
            </div>
            <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-secondary">Back to Quizzes</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="stats-grid" style="max-width: 860px;">
            <div class="stat-card stat-accent-primary">
                <div class="stat-label">Questions</div>
                <div class="stat-value"><c:out value="${quiz.questionCount}" /></div>
            </div>
            <div class="stat-card stat-accent-warning">
                <div class="stat-label">Time Limit</div>
                <div class="stat-value"><c:out value="${quiz.durationMinutes}" /> min</div>
            </div>
            <div class="stat-card stat-accent-info">
                <div class="stat-label">Total Marks</div>
                <div class="stat-value"><c:out value="${quiz.totalMarks}" /></div>
            </div>
            <div class="stat-card stat-accent-success">
                <div class="stat-label">Pass Percentage</div>
                <div class="stat-value"><c:out value="${quiz.passPercentage}" />%</div>
            </div>
        </div>

        <div class="card" style="max-width: 860px;">
            <div class="card-header">
                <h2>Instructions &amp; Rules</h2>
            </div>
            <div class="card-body">
                <c:if test="${not empty quiz.description}">
                    <p style="margin-top: 0;"><c:out value="${quiz.description}" /></p>
                </c:if>

                <ul style="padding-left: 20px; line-height: 1.9;">
                    <li>Once you click <strong>Start Quiz</strong>, the server records your start time and expiry time.</li>
                    <li>You have <strong><c:out value="${quiz.durationMinutes}" /> minutes</strong> to complete all <strong><c:out value="${quiz.questionCount}" /> questions</strong>.</li>
                    <li>Each question has four options with <strong>one correct answer</strong>.</li>
                    <li>Your selected answer is <strong>saved automatically</strong> to the database as soon as you choose an option.</li>
                    <li>If you refresh the page, your saved answers are restored and the timer continues from the server's expiry time.</li>
                    <li>When the timer reaches <strong>00:00</strong>, your quiz is <strong>automatically submitted</strong>.</li>
                    <li>Answers cannot be changed after expiry or final submission.</li>
                </ul>

                <div class="action-group" style="margin-top: 22px;">
                    <form method="post" action="${pageContext.request.contextPath}/student/quizzes/${quiz.quizId}/start" class="inline-form">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
                        <button type="submit" class="btn btn-primary btn-lg">Start Quiz Now</button>
                    </form>
                    <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-secondary btn-lg">Cancel</a>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
