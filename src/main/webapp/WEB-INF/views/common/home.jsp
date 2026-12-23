<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Welcome" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<header class="public-nav">
    <a href="${pageContext.request.contextPath}/" class="public-brand">
        <span class="brand-mark">Q</span>
        <span>QuizPro</span>
    </a>
    <div class="public-nav-actions">
        <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-sm">Student Login</a>
        <a href="${pageContext.request.contextPath}/admin/login" class="btn btn-secondary btn-sm">Admin Login</a>
        <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-sm">Register</a>
    </div>
</header>

<section class="hero">
    <span class="hero-eyebrow">Spring MVC 6 &bull; Jakarta EE 10 &bull; MySQL</span>
    <h1>Online Quiz Management System</h1>
    <p>
        Create timed multiple-choice quizzes, manage students, enforce server-side exam timers,
        auto-save answers seamlessly, and compute instant results with complete accuracy.
    </p>
    <div class="hero-actions">
        <a href="${pageContext.request.contextPath}/register" class="btn btn-primary btn-lg">Get Started as Student</a>
        <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-lg">Sign In</a>
        <a href="${pageContext.request.contextPath}/admin/login" class="btn btn-secondary btn-lg">Admin Portal</a>
    </div>
</section>

<section class="feature-grid">
    <div class="feature-card">
        <h3>Server-Authoritative Timer</h3>
        <p>Start and expiry timestamps live in MySQL (UTC). Refreshing the browser preserves your exact remaining time and auto-submits on expiry.</p>
    </div>
    <div class="feature-card">
        <h3>Auto-Save Answers</h3>
        <p>Every option selection saves immediately to MySQL with CSRF protection and server-side ownership validation.</p>
    </div>
    <div class="feature-card">
        <h3>Role-Based Security</h3>
        <p>BCrypt password hashing, session fixation protection, parameterized JDBC queries, and strict Admin/Student separation.</p>
    </div>
    <div class="feature-card">
        <h3>Instant Grading &amp; Analytics</h3>
        <p>Transactional scoring calculates marks, percentage, pass/fail status, question-by-question review, and quiz-wise admin reports.</p>
    </div>
</section>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
