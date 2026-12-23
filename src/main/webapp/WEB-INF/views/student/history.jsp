<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quiz History" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/student-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">My Quiz History</h1>
                <p class="page-subtitle">Review all your previous quiz attempts, scores, and pass/fail status.</p>
            </div>
            <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-primary">Take a Quiz</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="card">
            <div class="card-header">
                <h2>All Attempts (<c:out value="${attempts.size()}" />)</h2>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty attempts}">
                        <div class="empty-state">
                            <p>You have not attempted any quizzes yet.</p>
                            <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-primary">Browse Available Quizzes</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Quiz</th>
                                    <th>Started At</th>
                                    <th>Submitted At</th>
                                    <th>Score</th>
                                    <th>Percentage</th>
                                    <th>Status</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="att" items="${attempts}" varStatus="status">
                                    <tr>
                                        <td><c:out value="${status.index + 1}" /></td>
                                        <td><strong><c:out value="${att.quizTitle}" /></strong></td>
                                        <td><c:out value="${att.startedAtFormatted}" /></td>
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
                                            <c:choose>
                                                <c:when test="${att.status == 'IN_PROGRESS'}">
                                                    <a href="${pageContext.request.contextPath}/student/attempts/${att.attemptId}"
                                                       class="btn btn-primary btn-sm">Resume Quiz</a>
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
