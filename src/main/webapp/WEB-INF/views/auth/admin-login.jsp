<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Login" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="auth-wrapper">
    <header class="public-nav">
        <a href="${pageContext.request.contextPath}/" class="public-brand">
            <span class="brand-mark">Q</span>
            <span>QuizPro</span>
        </a>
        <div class="public-nav-actions">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-sm">Student Login</a>
        </div>
    </header>

    <div class="auth-center">
        <div class="auth-card">
            <h1>Admin Login</h1>
            <p class="auth-sub">Sign in to manage quizzes, questions, and student results.</p>

            <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

            <form method="post" action="${pageContext.request.contextPath}/admin/login">
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">

                <div class="form-group">
                    <label for="email">Administrator Email</label>
                    <input id="email" type="email" name="email" class="form-control"
                           value="<c:out value='${emailValue}' />"
                           placeholder="admin@example.com" required autofocus>
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input id="password" type="password" name="password" class="form-control"
                           placeholder="Enter administrator password" required>
                </div>

                <button type="submit" class="btn btn-primary btn-block btn-lg">Sign In to Console</button>
            </form>

            <div class="auth-footer">
                Student portal? <a href="${pageContext.request.contextPath}/login">Go to Student Login</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
