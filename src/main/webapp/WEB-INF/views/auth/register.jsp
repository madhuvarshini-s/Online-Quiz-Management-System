<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Registration" scope="request" />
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
            <h1>Create Student Account</h1>
            <p class="auth-sub">Register to start taking online quizzes.</p>

            <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

            <form method="post" action="${pageContext.request.contextPath}/register">
                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">

                <div class="form-group">
                    <label for="name">Full Name</label>
                    <input id="name" type="text" name="name" class="form-control"
                           value="<c:out value='${nameValue}' />"
                           placeholder="e.g., Aarav Sharma" minlength="2" maxlength="100" required autofocus>
                </div>

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input id="email" type="email" name="email" class="form-control"
                           value="<c:out value='${emailValue}' />"
                           placeholder="student@example.com" maxlength="150" required>
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input id="password" type="password" name="password" class="form-control"
                           placeholder="Minimum 6 characters" minlength="6" maxlength="72" required>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <input id="confirmPassword" type="password" name="confirmPassword" class="form-control"
                           placeholder="Re-enter your password" minlength="6" maxlength="72" required>
                </div>

                <button type="submit" class="btn btn-primary btn-block btn-lg">Register</button>
            </form>

            <div class="auth-footer">
                Already have an account? <a href="${pageContext.request.contextPath}/login">Sign In</a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
