<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Login" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="auth-wrapper">
    <header class="public-nav">
        <a href="${pageContext.request.contextPath}/" class="public-brand">
            <span class="brand-mark">Q</span>
            <span>QuizPro</span>
        </a>
        <div class="public-nav-actions">
            <a href="${pageContext.request.contextPath}/admin/login" class="btn btn-secondary btn-sm">Admin Login</a>
            <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Register</a>
        </div>
    </header>

    <div class="auth-center">
        <div class="auth-card">
            <h1>Student Login</h1>
            <p class="auth-sub">Sign in to attend quizzes and view your results.</p>

            <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

            <form method="post" action="${pageContext.request.contextPath}/login">
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input id="email" type="email" name="email" class="form-control"
                           value="<c:out value='${emailValue}' />"
                           placeholder="student@example.com" required autofocus>
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input id="password" type="password" name="password" class="form-control"
                           placeholder="Enter your password" required>
                </div>

                <button type="submit" class="btn btn-primary btn-block btn-lg">Sign In</button>
            </form>

            <div class="auth-footer">
                New student? <a href="${pageContext.request.contextPath}/register">Create an account</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
