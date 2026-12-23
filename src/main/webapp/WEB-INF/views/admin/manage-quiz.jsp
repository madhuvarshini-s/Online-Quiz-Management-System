<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage Quiz" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title"><c:out value="${quiz.title}" /></h1>
                <p class="page-subtitle">
                    <c:out value="${empty quiz.description ? 'Manage quiz details, questions, and publication status.' : quiz.description}" />
                </p>
            </div>
            <div class="action-group">
                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/questions/new"
                   class="btn btn-primary">+ Add Question</a>
                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/edit"
                   class="btn btn-secondary">Edit Details</a>
                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/results"
                   class="btn btn-secondary">View Results</a>
                <a href="${pageContext.request.contextPath}/admin/dashboard"
                   class="btn btn-secondary">Dashboard</a>
            </div>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="stats-grid">
            <div class="stat-card stat-accent-primary">
                <div class="stat-label">Status</div>
                <div style="margin-top: 8px;">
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
                </div>
            </div>
            <div class="stat-card stat-accent-info">
                <div class="stat-label">Duration</div>
                <div class="stat-value"><c:out value="${quiz.durationMinutes}" /> min</div>
            </div>
            <div class="stat-card stat-accent-warning">
                <div class="stat-label">Questions / Sum Marks</div>
                <div class="stat-value"><c:out value="${quiz.questionCount}" /></div>
                <div class="form-hint">Sum: <c:out value="${quiz.sumQuestionMarks}" /> (Target: <c:out value="${quiz.totalMarks}" />)</div>
            </div>
            <div class="stat-card stat-accent-success">
                <div class="stat-label">Pass Threshold / Attempts</div>
                <div class="stat-value"><c:out value="${quiz.passPercentage}" />%</div>
                <div class="form-hint"><c:out value="${quiz.attemptCount}" /> student(s) attempted</div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h2>Quiz Controls</h2>
                <div class="action-group">
                    <c:if test="${quiz.status != 'PUBLISHED'}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/publish" class="inline-form">
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
                            <button type="submit" class="btn btn-success btn-sm">Publish Quiz</button>
                        </form>
                    </c:if>
                    <c:if test="${quiz.status == 'PUBLISHED'}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/close" class="inline-form"
                              data-confirm="Close this quiz so no new attempts can be started?">
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
                            <button type="submit" class="btn btn-warning btn-sm">Close Quiz</button>
                        </form>
                    </c:if>
                    <form method="post" action="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/delete" class="inline-form"
                          data-confirm="Delete this quiz and all its questions, options, and student attempts permanently?">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
                        <button type="submit" class="btn btn-danger btn-sm">Delete Quiz</button>
                    </form>
                </div>
            </div>
        </div>

        <c:if test="${quiz.questionCount > 0 and quiz.sumQuestionMarks != quiz.totalMarks}">
            <div class="alert alert-info">
                Note: The sum of question marks (<strong><c:out value="${quiz.sumQuestionMarks}" /></strong>) differs from
                the configured total marks (<strong><c:out value="${quiz.totalMarks}" /></strong>).
                Automatic percentage grading uses the sum of question marks so scores remain accurate.
            </div>
        </c:if>

        <div class="card">
            <div class="card-header">
                <h2>Questions (<c:out value="${questions.size()}" />)</h2>
                <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/questions/new"
                   class="btn btn-primary btn-sm">+ Add Question</a>
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty questions}">
                        <div class="empty-state">
                            <p>No questions added yet. Add at least one question before publishing this quiz.</p>
                            <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/questions/new"
                               class="btn btn-primary">Add First Question</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="q" items="${questions}" varStatus="status">
                            <div class="question-item">
                                <div class="question-item-header">
                                    <div>
                                        <strong>Q<c:out value="${status.index + 1}" />. <c:out value="${q.questionText}" /></strong>
                                        <span class="badge badge-info" style="margin-left: 8px;"><c:out value="${q.marks}" /> mark(s)</span>
                                    </div>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/questions/${q.questionId}/delete"
                                          class="inline-form"
                                          data-confirm="Remove this question from the quiz?">
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">
                                        <button type="submit" class="btn btn-danger btn-sm">Remove</button>
                                    </form>
                                </div>
                                <div class="option-list">
                                    <c:forEach var="opt" items="${q.options}" varStatus="optStatus">
                                        <div class="option-chip ${opt.correct ? 'is-correct' : ''}">
                                            <c:out value="${opt.optionText}" />
                                            <c:if test="${opt.correct}"> (Correct)</c:if>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
