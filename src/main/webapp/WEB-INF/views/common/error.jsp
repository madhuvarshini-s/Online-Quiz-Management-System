<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Error" scope="request" />
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<div class="error-page">
    <div class="error-card">
        <div class="error-code"><c:out value="${empty statusCode ? 500 : statusCode}" /></div>
        <h1 style="margin: 0 0 10px;"><c:out value="${empty errorTitle ? 'Something went wrong' : errorTitle}" /></h1>
        <p style="color: var(--text-muted); margin: 0 0 24px;">
            <c:out value="${empty errorMessage ? 'An unexpected error occurred. Please try again.' : errorMessage}" />
        </p>
        <div class="action-group" style="justify-content: center;">
            <a href="${pageContext.request.contextPath}/" class="btn btn-primary">Back to Home</a>
            <button type="button" onclick="history.back()" class="btn btn-secondary">Go Back</button>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
