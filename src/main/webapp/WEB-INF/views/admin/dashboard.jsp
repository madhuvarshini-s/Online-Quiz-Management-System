<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">Admin Dashboard</h1>
                <p class="page-subtitle">Manage quizzes, monitor student participation, and review results.</p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/quizzes/new" class="btn btn-primary">+ Create New Quiz</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="stats-grid">
            <div class="stat-card stat-accent-primary">
                <div class="stat-label">Total Quizzes</div>
                <div class="stat-value"><c:out value="${totalQuizzes}" /></div>
            </div>
            <div class="stat-card stat-accent-success">
                <div class="stat-label">Published Quizzes</div>
                <div class="stat-value"><c:out value="${publishedQuizzes}" /></div>
            </div>
            <div class="stat-card stat-accent-info">
                <div class="stat-label">Registered Students</div>
                <div class="stat-value"><c:out value="${totalStudents}" /></div>
            </div>
            <div class="stat-card stat-accent-warning">
                <div class="stat-label">Total Quiz Attempts</div>
                <div class="stat-value"><c:out value="${totalAttempts}" /></div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h2>All Quizzes</h2>
                <a href="${pageContext.request.contextPath}/admin/quizzes/new" class="btn btn-secondary btn-sm">Add Quiz</a>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty quizzes}">
                        <div class="empty-state">
                            <p>No quizzes created yet. Create your first quiz to get started.</p>
                            <a href="${pageContext.request.contextPath}/admin/quizzes/new" class="btn btn-primary">Create Quiz</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>Quiz Title</th>
                                    <th>Duration</th>
                                    <th>Questions</th>
                                    <th>Total Marks</th>
                                    <th>Pass %</th>
                                    <th>Students Attempted</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="quiz" items="${quizzes}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${quiz.title}" /></strong>
                                            <div class="form-hint">Created <c:out value="${quiz.createdAtFormatted}" /></div>
                                        </td>
                                        <td><c:out value="${quiz.durationMinutes}" /> min</td>
                                        <td><c:out value="${quiz.questionCount}" /></td>
                                        <td><c:out value="${quiz.totalMarks}" /></td>
                                        <td><c:out value="${quiz.passPercentage}" />%</td>
                                        <td><c:out value="${quiz.attemptCount}" /></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${quiz.status == 'PUBLISHED'}">
                                                    <span class="badge badge-published">PUBLISHED</span>
                                                </c:when>
                                                <c:when test="${quiz.status == 'CLOSED'}">
                                                    <span class="badge badge-closed">CLOSED</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-draft">DRAFT</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div class="action-group">
                                                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}"
                                                   class="btn btn-primary btn-sm">Manage</a>
                                                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/results"
                                                   class="btn btn-secondary btn-sm">Results</a>
                                                <form method="post"
                                                      action="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/delete"
                                                      class="inline-form"
                                                      data-confirm="Delete this quiz and all its questions, options, and attempts permanently?">
                                                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
                                                    <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h2>Recent Attempts</h2>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty recentAttempts}">
                        <div class="empty-state">
                            <p>No student attempts recorded yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>Student</th>
                                    <th>Quiz</th>
                                    <th>Score</th>
                                    <th>Percentage</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="att" items="${recentAttempts}">
                                    <tr>
                                        <td><c:out value="${att.studentName}" /></td>
                                        <td><c:out value="${att.quizTitle}" /></td>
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
                                               class="btn btn-secondary btn-sm">View</a>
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
