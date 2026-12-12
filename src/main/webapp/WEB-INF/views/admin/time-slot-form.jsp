<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title><c:out value="${formTitle}"/> - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4" style="max-width: 560px">
    <h1 class="h4 page-title mb-3"><c:out value="${formTitle}"/></h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <div class="card">
        <div class="card-body p-4">
            <form:form method="post" action="${pageContext.request.contextPath}${formAction}" modelAttribute="timeSlotForm">
                <div class="mb-3">
                    <label class="form-label" for="startTime">Giờ bắt đầu</label>
                    <form:input path="startTime" type="time" cssClass="form-control"/>
                    <form:errors path="startTime" cssClass="text-danger small"/>
                </div>
                <div class="mb-4">
                    <label class="form-label" for="endTime">Giờ kết thúc</label>
                    <form:input path="endTime" type="time" cssClass="form-control"/>
                    <form:errors path="endTime" cssClass="text-danger small"/>
                </div>
                <div class="d-flex gap-2">
                    <button class="btn btn-success px-4" type="submit">Lưu</button>
                    <a class="btn btn-outline-secondary" href="<c:url value='/admin/time-slots'/>">Hủy</a>
                </div>
            </form:form>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
