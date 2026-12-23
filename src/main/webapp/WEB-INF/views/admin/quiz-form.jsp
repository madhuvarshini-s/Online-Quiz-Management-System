<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${editMode ? 'Edit Quiz' : 'Create Quiz'}" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title"><c:out value="${editMode ? 'Edit Quiz' : 'Create New Quiz'}" /></h1>
                <p class="page-subtitle">Configure quiz title, time limit, marks, and passing threshold.</p>
            </div>
            <a href="${pageContext.request.contextPath}${editMode ? '/admin/quizzes/' : '/admin/dashboard'}${editMode ? quiz.quizId : ''}"
               class="btn btn-secondary">Back</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="card" style="max-width: 760px;">
            <div class="card-body">
                <c:choose>
                    <c:when test="${editMode}">
                        <c:set var="formAction" value="/admin/quizzes/${quiz.quizId}/edit" />
                    </c:when>
                    <c:otherwise>
                        <c:set var="formAction" value="/admin/quizzes/new" />
                    </c:otherwise>
                </c:choose>
                <form method="post" action="${pageContext.request.contextPath}${formAction}">
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">

                    <div class="form-group">
                        <label for="title">Quiz Title *</label>
                        <input id="title" type="text" name="title" class="form-control"
                               value="<c:out value='${titleValue}' />"
                               placeholder="e.g., Java Programming Fundamentals"
                               minlength="3" maxlength="200" required autofocus>
                    </div>

                    <div class="form-group">
                        <label for="description">Description / Instructions</label>
                        <textarea id="description" name="description" class="form-control"
                                  placeholder="Explain topics covered and any rules for students..."><c:out value="${descriptionValue}" /></textarea>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label for="durationMinutes">Duration (Minutes) *</label>
                            <input id="durationMinutes" type="number" name="durationMinutes" class="form-control"
                                   value="<c:out value='${empty durationValue ? 30 : durationValue}' />"
                                   min="1" max="600" required>
                            <div class="form-hint">Enforced server-side via UTC expiry timestamp.</div>
                        </div>

                        <div class="form-group">
                            <label for="totalMarks">Total Marks *</label>
                            <input id="totalMarks" type="number" name="totalMarks" class="form-control"
                                   value="<c:out value='${empty totalMarksValue ? 20 : totalMarksValue}' />"
                                   min="0.5" step="0.5" required>
                            <div class="form-hint">Displayed on quiz card and instructions.</div>
                        </div>

                        <div class="form-group">
                            <label for="passPercentage">Pass Percentage (%) *</label>
                            <input id="passPercentage" type="number" name="passPercentage" class="form-control"
                                   value="<c:out value='${empty passPctValue ? 40 : passPctValue}' />"
                                   min="0" max="100" step="0.5" required>
                            <div class="form-hint">Minimum percentage required to pass.</div>
                        </div>
                    </div>

                    <div class="action-group" style="margin-top: 10px;">
                        <button type="submit" class="btn btn-primary btn-lg">
                            <c:out value="${editMode ? 'Save Changes' : 'Create Quiz & Add Questions'}" />
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-secondary btn-lg">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
