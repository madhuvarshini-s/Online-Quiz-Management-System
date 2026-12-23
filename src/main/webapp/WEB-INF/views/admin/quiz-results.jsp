<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quiz Results" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">Results: <c:out value="${quiz.title}" /></h1>
                <p class="page-subtitle">Pass threshold: <c:out value="${quiz.passPercentage}" />% &bull; Duration: <c:out value="${quiz.durationMinutes}" /> min</p>
            </div>
            <div class="action-group">
                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}" class="btn btn-secondary">Manage Quiz</a>
                <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Dashboard</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="stats-grid">
            <div class="stat-card stat-accent-primary">
                <div class="stat-label">Unique Students Attempted</div>
                <div class="stat-value"><c:out value="${stats.uniqueStudentsAttempted}" /></div>
            </div>
            <div class="stat-card stat-accent-info">
                <div class="stat-label">Submitted / Total Attempts</div>
                <div class="stat-value"><c:out value="${stats.submittedAttempts}" /> / <c:out value="${stats.totalAttempts}" /></div>
            </div>
            <div class="stat-card stat-accent-success">
                <div class="stat-label">Average / Highest %</div>
                <div class="stat-value"><c:out value="${stats.averagePercentage}" />%</div>
                <div class="form-hint">Highest: <c:out value="${stats.highestPercentage}" />%</div>
            </div>
            <div class="stat-card stat-accent-warning">
                <div class="stat-label">Passed Attempts</div>
                <div class="stat-value"><c:out value="${stats.passedCount}" /></div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h2>Student Attempts (<c:out value="${attempts.size()}" />)</h2>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty attempts}">
                        <div class="empty-state">
                            <p>No students have attempted this quiz yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>Student</th>
                                    <th>Email</th>
                                    <th>Submitted At</th>
                                    <th>Score</th>
                                    <th>Percentage</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="att" items="${attempts}">
                                    <tr>
                                        <td><strong><c:out value="${att.studentName}" /></strong></td>
                                        <td><c:out value="${att.studentEmail}" /></td>
                                        <td><c:out value="${att.submittedAtFormatted}" /></td>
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
                                            <a href="${pageContext.request.contextPath}/admin/attempts/${att.attemptId}/result"
                                               class="btn btn-secondary btn-sm">Review</a>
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
