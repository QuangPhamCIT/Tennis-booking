<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty success}">
    <div class="alert alert-success d-flex align-items-center gap-2 shadow-sm">
        <i class="bi bi-check-circle-fill"></i><span><c:out value="${success}"/></span>
    </div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-danger d-flex align-items-center gap-2 shadow-sm">
        <i class="bi bi-exclamation-triangle-fill"></i><span><c:out value="${error}"/></span>
    </div>
</c:if>
