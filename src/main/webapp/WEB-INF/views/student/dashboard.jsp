<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Dashboard" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/student-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">Welcome, <c:out value="${sessionScope.loggedInUser.name}" /></h1>
                <p class="page-subtitle">Choose a published quiz below or review your previous attempts.</p>
            </div>
            <a href="${pageContext.request.contextPath}/student/history" class="btn btn-secondary">View Full History</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="stats-grid">
            <div class="stat-card stat-accent-primary">
                <div class="stat-label">Available Quizzes</div>
                <div class="stat-value"><c:out value="${publishedQuizzes.size()}" /></div>
            </div>
            <div class="stat-card stat-accent-success">
                <div class="stat-label">Completed Attempts</div>
                <div class="stat-value"><c:out value="${completedCount}" /></div>
            </div>
        </div>

        <h2 style="margin: 0 0 14px; font-size: 19px;">Published Quizzes</h2>
        <c:choose>
            <c:when test="${empty publishedQuizzes}">
                <div class="card">
                    <div class="empty-state">
                        <p>No published quizzes are available right now. Please check back later.</p>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="quiz-grid" style="margin-bottom: 28px;">
                    <c:forEach var="quiz" items="${publishedQuizzes}">
                        <div class="quiz-card">
                            <div>
                                <h3><c:out value="${quiz.title}" /></h3>
                                <p>
                                    <c:out value="${empty quiz.description ? 'Multiple-choice online assessment.' : quiz.description}" />
                                </p>
                            </div>
                            <div>
                                <div class="quiz-meta" style="margin-bottom: 14px;">
                                    <span class="meta-pill"><c:out value="${quiz.questionCount}" /> Questions</span>
                                    <span class="meta-pill"><c:out value="${quiz.durationMinutes}" /> Min</span>
                                    <span class="meta-pill"><c:out value="${quiz.totalMarks}" /> Marks</span>
                                    <span class="meta-pill">Pass: <c:out value="${quiz.passPercentage}" />%</span>
                                </div>
                                <a href="${pageContext.request.contextPath}/student/quizzes/${quiz.quizId}/instructions"
                                   class="btn btn-primary btn-block">View Instructions &amp; Start</a>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>

        <div class="card">
            <div class="card-header">
                <h2>Recent Attempts</h2>
                <a href="${pageContext.request.contextPath}/student/history" class="btn btn-secondary btn-sm">See All</a>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty recentAttempts}">
                        <div class="empty-state">
                            <p>You have not attempted any quizzes yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>Quiz</th>
                                    <th>Started At</th>
                                    <th>Score</th>
                                    <th>Percentage</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="att" items="${recentAttempts}">
                                    <tr>
                                        <td><strong><c:out value="${att.quizTitle}" /></strong></td>
                                        <td><c:out value="${att.startedAtFormatted}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${att.status == 'SUBMITTED'}">
                                                    <c:out value="${att.score}" /> / <c:out value="${att.maxMarks}" />
                                                </c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${att.status == 'SUBMITTED'}">
                                                    <c:out value="${att.percentage}" />%
                                                </c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${att.status == 'IN_PROGRESS'}">
                                                    <span class="badge badge-progress">IN PROGRESS</span>
                                                </c:when>
                                                <c:when test="${att.passed}">
                                                    <span class="badge badge-pass">PASS</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-fail">FAIL</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${att.status == 'IN_PROGRESS'}">
                                                    <a href="${pageContext.request.contextPath}/student/attempts/${att.attemptId}"
                                                       class="btn btn-primary btn-sm">Resume</a>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${pageContext.request.contextPath}/student/attempts/${att.attemptId}/result"
                                                       class="btn btn-secondary btn-sm">View Result</a>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
