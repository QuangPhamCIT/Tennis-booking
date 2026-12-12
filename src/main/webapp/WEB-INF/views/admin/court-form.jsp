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
<main class="container py-4" style="max-width: 660px">
    <h1 class="h4 page-title mb-3"><c:out value="${formTitle}"/></h1>
    <div class="card">
        <div class="card-body p-4">
            <form:form method="post" action="${pageContext.request.contextPath}${formAction}" modelAttribute="courtForm">
                <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
                <div class="mb-3">
                    <label class="form-label" for="code">Mã sân</label>
                    <form:input path="code" cssClass="form-control" placeholder="VD: S01" maxlength="20"/>
                    <div class="form-text">Mã riêng, không trùng, tự viết hoa. Gồm chữ, số, gạch ngang/dưới.</div>
                    <form:errors path="code" cssClass="text-danger small"/>
                </div>                <div class="mb-3">
                    <label class="form-label" for="name">Tên sân</label>
                    <form:input path="name" cssClass="form-control"/>
                    <form:errors path="name" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="description">Mô tả</label>
                    <form:textarea path="description" rows="3" cssClass="form-control"/>
                    <form:errors path="description" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="pricePerHour">Đơn giá mỗi giờ (đ)</label>
                    <form:input path="pricePerHour" type="number" step="1000" min="0" cssClass="form-control"/>
                    <form:errors path="pricePerHour" cssClass="text-danger small"/>
                </div>
                <div class="mb-4">
                    <label class="form-label" for="status">Trạng thái</label>
                    <form:select path="status" cssClass="form-select">
                        <form:option value="ACTIVE" label="Hoạt động"/>
                        <form:option value="MAINTENANCE" label="Bảo trì"/>
                    </form:select>
                    <form:errors path="status" cssClass="text-danger small"/>
                </div>
                <div class="d-flex gap-2">
                    <button class="btn btn-success px-4" type="submit">Lưu</button>
                    <a class="btn btn-outline-secondary" href="<c:url value='/admin/courts'/>">Hủy</a>
                </div>
            </form:form>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
