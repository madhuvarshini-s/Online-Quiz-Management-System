<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty successMessage}">
    <div class="alert alert-success"><c:out value="${successMessage}" /></div>
</c:if>
<c:if test="${not empty warningMessage}">
    <div class="alert alert-warning"><c:out value="${warningMessage}" /></div>
</c:if>
<c:if test="${not empty errorMessage}">
    <div class="alert alert-danger"><c:out value="${errorMessage}" /></div>
</c:if>
