<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Đăng nhập - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<div class="auth-wrap">
    <div class="container py-4" style="max-width: 440px">
        <div class="card auth-card shadow-lg">
            <div class="card-body p-4 p-md-5">
                <div class="text-center mb-4">
                    <i class="bi bi-circle-fill auth-logo"></i>
                    <h1 class="h4 page-title mt-2 mb-1">Tennis Booking</h1>
                    <p class="text-muted small mb-0">Đăng nhập để đặt sân</p>
                </div>
                <c:if test="${param.error != null}"><div class="alert alert-danger py-2">Sai tên đăng nhập hoặc mật khẩu</div></c:if>
                <c:if test="${param.logout != null}"><div class="alert alert-info py-2">Bạn đã đăng xuất</div></c:if>
                <c:if test="${registered}"><div class="alert alert-success py-2">Đăng ký thành công, hãy đăng nhập</div></c:if>
                <form method="post" action="<c:url value='/login'/>">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <div class="mb-3">
                        <label class="form-label" for="username">Tên đăng nhập</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-person"></i></span>
                            <input class="form-control" id="username" name="username" required autofocus>
                        </div>
                    </div>
                    <div class="mb-4">
                        <label class="form-label" for="password">Mật khẩu</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-lock"></i></span>
                            <input class="form-control" id="password" name="password" type="password" required>
                        </div>
                    </div>
                    <button class="btn btn-success w-100 py-2" type="submit">Đăng nhập</button>
                </form>
                <p class="text-center mt-4 mb-0 small">Chưa có tài khoản? <a href="<c:url value='/register'/>" class="fw-semibold">Đăng ký</a></p>
            </div>
        </div>
    </div>
</div>
</body>
</html>
