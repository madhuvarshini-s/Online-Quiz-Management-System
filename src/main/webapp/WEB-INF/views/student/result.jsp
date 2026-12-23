<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quiz Result" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <c:choose>
        <c:when test="${isAdminView}">
            <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />
        </c:when>
        <c:otherwise>
            <jsp:include page="/WEB-INF/views/common/student-sidebar.jsp" />
        </c:otherwise>
    </c:choose>

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">Result: <c:out value="${summary.quizTitle}" /></h1>
                <p class="page-subtitle">
                    <c:if test="${isAdminView}">
                        Student: <strong><c:out value="${summary.studentName}" /></strong> (<c:out value="${summary.studentEmail}" />) &bull;
                    </c:if>
                    Submitted: <c:out value="${summary.submittedAtFormatted}" />
                </p>
            </div>
            <div class="action-group">
                <c:choose>
                    <c:when test="${isAdminView}">
                        <a href="${pageContext.request.contextPath}/admin/quizzes/${summary.quizId}/results"
                           class="btn btn-secondary">Quiz Results</a>
                        <a href="${pageContext.request.contextPath}/admin/students/${summary.studentId}/results"
                           class="btn btn-secondary">Student History</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/student/history" class="btn btn-secondary">My History</a>
                        <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-primary">Available Quizzes</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="result-banner ${summary.status == 'IN_PROGRESS' ? '' : (summary.passed ? 'passed' : 'failed')}">
            <div>
                <div class="stat-label">Final Score</div>
                <div class="result-score-big">
                    <c:choose>
                        <c:when test="${summary.status == 'SUBMITTED'}">
                            <c:out value="${summary.score}" /> / <c:out value="${summary.maxMarks}" />
                        </c:when>
                        <c:otherwise>In Progress</c:otherwise>
                    </c:choose>
                </div>
                <div class="form-hint" style="font-size: 14px; margin-top: 4px;">
                    Pass requirement: <c:out value="${summary.passPercentage}" />%
                </div>
            </div>

            <div style="text-align: right;">
                <c:if test="${summary.status == 'SUBMITTED'}">
                    <div class="result-score-big" style="font-size: 36px;">
                        <c:out value="${summary.percentage}" />%
                    </div>
                </c:if>
                <div style="margin-top: 8px;">
                    <c:choose>
                        <c:when test="${summary.status == 'IN_PROGRESS'}">
                            <span class="badge badge-progress" style="font-size: 14px; padding: 6px 14px;">IN PROGRESS</span>
                        </c:when>
                        <c:when test="${summary.passed}">
                            <span class="badge badge-pass" style="font-size: 14px; padding: 6px 16px;">PASSED</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge badge-fail" style="font-size: 14px; padding: 6px 16px;">FAILED</span>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h2>Answer Review</h2>
            </div>
            <div class="card-body">
                <c:forEach var="item" items="${reviewItems}" varStatus="status">
                    <div class="question-item">
                        <div class="question-item-header">
                            <strong>Q<c:out value="${status.index + 1}" />. <c:out value="${item.questionText}" /></strong>
                            <c:choose>
                                <c:when test="${item.correct}">
                                    <span class="badge badge-pass">Correct (+<c:out value="${item.marks}" />)</span>
                                </c:when>
                                <c:when test="${not item.answered}">
                                    <span class="badge badge-draft">Unanswered (0)</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge badge-fail">Incorrect (0)</span>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <div style="font-size: 14px; line-height: 1.7;">
                            <div>
                                <strong>Selected Answer:</strong>
                                <c:choose>
                                    <c:when test="${item.answered}">
                                        <span style="color: ${item.correct ? 'var(--success)' : 'var(--danger)'}; font-weight: 600;">
                                            <c:out value="${item.selectedOptionText}" />
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="color: var(--text-muted);">Not answered</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <c:if test="${not item.correct}">
                                <div>
                                    <strong>Correct Answer:</strong>
                                    <span style="color: var(--success); font-weight: 600;">
                                        <c:out value="${item.correctOptionText}" />
                                    </span>
                                </div>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
