<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Thông tin cá nhân - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4" style="max-width: 660px">
    <h1 class="h4 page-title mb-3">Thông tin cá nhân</h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <div class="card mb-4">
        <div class="card-body p-4">
            <p>Tên đăng nhập: <strong><c:out value="${pageContext.request.userPrincipal.name}"/></strong></p>
            <form:form method="post" action="${pageContext.request.contextPath}/profile/update" modelAttribute="profileForm">
                <div class="mb-3">
                    <label class="form-label" for="fullName">Họ và tên</label>
                    <form:input path="fullName" cssClass="form-control" maxlength="100"/>
                    <form:errors path="fullName" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="phone">Số điện thoại</label>
                    <form:input path="phone" cssClass="form-control" maxlength="20"/>
                    <form:errors path="phone" cssClass="text-danger small"/>
                </div>
                <button class="btn btn-success" type="submit">Lưu thông tin</button>
            </form:form>
        </div>
    </div>
    <div class="card">
        <div class="card-body p-4">
            <h2 class="h5 mb-3">Đổi mật khẩu</h2>
            <form:form method="post" action="${pageContext.request.contextPath}/profile/change-password" modelAttribute="changePasswordForm">
                <form:errors path="" cssClass="text-danger d-block mb-3"/>
                <div class="mb-3">
                    <label class="form-label" for="currentPassword">Mật khẩu hiện tại</label>
                    <form:password path="currentPassword" cssClass="form-control" autocomplete="current-password"/>
                    <form:errors path="currentPassword" cssClass="text-danger small"/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="newPassword">Mật khẩu mới</label>
                    <form:password path="newPassword" cssClass="form-control" autocomplete="new-password"/>
                    <div class="form-text">Mật khẩu từ 6 đến 72 ký tự.</div>
                    <form:errors path="newPassword" cssClass="text-danger small"/>
                </div>
                <button class="btn btn-outline-success" type="submit">Đổi mật khẩu</button>
            </form:form>
        </div>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
