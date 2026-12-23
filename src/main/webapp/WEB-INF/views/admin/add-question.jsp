<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Add Question" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="app-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <main class="main-area">
        <div class="page-header">
            <div>
                <h1 class="page-title">Add Question</h1>
                <p class="page-subtitle">Quiz: <strong><c:out value="${quiz.title}" /></strong></p>
            </div>
            <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}" class="btn btn-secondary">Back to Quiz</a>
        </div>

        <jsp:include page="/WEB-INF/views/common/alerts.jsp" />

        <div class="card" style="max-width: 780px;">
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}/questions/new">
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}' />">

                    <div class="form-group">
                        <label for="questionText">Question Text *</label>
                        <textarea id="questionText" name="questionText" class="form-control"
                                  placeholder="Enter your multiple-choice question..." required autofocus><c:out value="${questionTextValue}" /></textarea>
                    </div>

                    <div class="form-group" style="max-width: 220px;">
                        <label for="marks">Marks *</label>
                        <input id="marks" type="number" name="marks" class="form-control"
                               value="<c:out value='${empty marksValue ? 1 : marksValue}' />"
                               min="0.5" step="0.5" required>
                    </div>

                    <div class="form-group">
                        <label>Options (Enter exactly 4 options and select 1 correct answer) *</label>

                        <div class="option-input-row">
                            <label class="correct-radio-label">
                                <input type="radio" name="correctIndex" value="0"
                                       ${correctIndexValue == '0' ? 'checked' : ''} required>
                                Option A
                            </label>
                            <input type="text" name="optionA" class="form-control"
                                   value="<c:out value='${optionAValue}' />"
                                   placeholder="Enter option A" maxlength="500" required>
                        </div>

                        <div class="option-input-row">
                            <label class="correct-radio-label">
                                <input type="radio" name="correctIndex" value="1"
                                       ${correctIndexValue == '1' ? 'checked' : ''} required>
                                Option B
                            </label>
                            <input type="text" name="optionB" class="form-control"
                                   value="<c:out value='${optionBValue}' />"
                                   placeholder="Enter option B" maxlength="500" required>
                        </div>

                        <div class="option-input-row">
                            <label class="correct-radio-label">
                                <input type="radio" name="correctIndex" value="2"
                                       ${correctIndexValue == '2' ? 'checked' : ''} required>
                                Option C
                            </label>
                            <input type="text" name="optionC" class="form-control"
                                   value="<c:out value='${optionCValue}' />"
                                   placeholder="Enter option C" maxlength="500" required>
                        </div>

                        <div class="option-input-row">
                            <label class="correct-radio-label">
                                <input type="radio" name="correctIndex" value="3"
                                       ${correctIndexValue == '3' ? 'checked' : ''} required>
                                Option D
                            </label>
                            <input type="text" name="optionD" class="form-control"
                                   value="<c:out value='${optionDValue}' />"
                                   placeholder="Enter option D" maxlength="500" required>
                        </div>
                        <div class="form-hint">Select the radio button next to the single correct option.</div>
                    </div>

                    <div class="action-group" style="margin-top: 14px;">
                        <button type="submit" name="saveAction" value="another" class="btn btn-primary">
                            Save &amp; Add Another
                        </button>
                        <button type="submit" name="saveAction" value="done" class="btn btn-success">
                            Save &amp; Finish
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/quizzes/${quiz.quizId}" class="btn btn-secondary">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
