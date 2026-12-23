<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Results" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title"><c:out value="${student.name}" /></h1>
                <p class="page-subtitle"><c:out value="${student.email}" /> &bull; Registered <c:out value="${student.createdAtFormatted}" /></p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary">Back to Students</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="card">
            <div class="card-header">
                <h2>Attempt History (<c:out value="${attempts.size()}" />)</h2>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty attempts}">
                        <div class="empty-state">
                            <p>This student has not attempted any quizzes yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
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
                                <c:forEach var="att" items="${attempts}">
                                    <tr>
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
