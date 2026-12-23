<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="sidebar">
    <div class="sidebar-brand">
        <span class="brand-mark">Q</span>
        <div>
            <span class="brand-text">QuizPro</span>
            <span class="brand-sub">Admin Console</span>
        </div>
    </div>

    <nav class="sidebar-nav">
        <a href="${pageContext.request.contextPath}/admin/dashboard"
           class="nav-link ${activeNav == 'dashboard' ? 'active' : ''}">Dashboard &amp; Quizzes</a>
        <a href="${pageContext.request.contextPath}/admin/quizzes/new"
           class="nav-link ${activeNav == 'create-quiz' ? 'active' : ''}">Create New Quiz</a>
        <a href="${pageContext.request.contextPath}/admin/students"
           class="nav-link ${activeNav == 'students' ? 'active' : ''}">Manage Students</a>
    </nav>

    <div class="sidebar-footer">
        <div class="user-chip">
            <div class="user-chip-name"><c:out value="${sessionScope.loggedInUser.name}" /></div>
            <div class="user-chip-role">Administrator</div>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/logout">
            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
            <button type="submit" class="btn btn-ghost-dark btn-block btn-sm">Sign Out</button>
        </form>
    </div>
</aside>
