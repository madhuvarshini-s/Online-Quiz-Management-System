<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Registered Students" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">Registered Students</h1>
                <p class="page-subtitle">View all registered student accounts and open individual result histories.</p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary">Dashboard</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="card">
            <div class="card-header">
                <h2>Students (<c:out value="${students.size()}" />)</h2>
            </div>
            <div class="table-wrap">
                <c:choose>
                    <c:when test="${empty students}">
                        <div class="empty-state">
                            <p>No students have registered yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <table>
                            <thead>
                                <tr>
                                    <th>#</th>
                                    <th>Full Name</th>
                                    <th>Email</th>
                                    <th>Registered On</th>
                                    <th>Results</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="student" items="${students}" varStatus="status">
                                    <tr>
                                        <td><c:out value="${status.index + 1}" /></td>
                                        <td><strong><c:out value="${student.name}" /></strong></td>
                                        <td><c:out value="${student.email}" /></td>
                                        <td><c:out value="${student.createdAtFormatted}" /></td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/admin/students/${student.userId}/results"
                                               class="btn btn-primary btn-sm">View Results</a>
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
