<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Đăng ký - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<div class="auth-wrap">
    <div class="container py-4" style="max-width: 500px">
        <div class="card auth-card shadow-lg">
            <div class="card-body p-4 p-md-5">
                <div class="text-center mb-4">
                    <i class="bi bi-circle-fill auth-logo"></i>
                    <h1 class="h4 page-title mt-2 mb-1">Đăng ký tài khoản</h1>
                    <p class="text-muted small mb-0">Tạo tài khoản khách hàng để đặt sân</p>
                </div>
                <form:form method="post" action="${pageContext.request.contextPath}/register" modelAttribute="registerForm">
                    <div class="mb-3">
                        <label class="form-label" for="username">Tên đăng nhập</label>
                        <form:input path="username" cssClass="form-control"/>
                        <form:errors path="username" cssClass="text-danger small"/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="password">Mật khẩu</label>
                        <form:password path="password" cssClass="form-control"/>
                        <form:errors path="password" cssClass="text-danger small"/>
                    </div>
                    <div class="mb-3">
                        <label class="form-label" for="fullName">Họ và tên</label>
                        <form:input path="fullName" cssClass="form-control"/>
                        <form:errors path="fullName" cssClass="text-danger small"/>
                    </div>
                    <div class="mb-4">
                        <label class="form-label" for="phone">Số điện thoại</label>
                        <form:input path="phone" cssClass="form-control"/>
                        <form:errors path="phone" cssClass="text-danger small"/>
                    </div>
                    <button class="btn btn-success w-100 py-2" type="submit">Đăng ký</button>
                </form:form>
                <p class="text-center mt-4 mb-0 small">Đã có tài khoản? <a href="<c:url value='/login'/>" class="fw-semibold">Đăng nhập</a></p>
            </div>
        </div>
    </div>
</div>
</body>
</html>
