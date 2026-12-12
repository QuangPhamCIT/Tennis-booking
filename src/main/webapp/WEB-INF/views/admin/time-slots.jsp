<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Quản lý khung giờ - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4" style="max-width: 800px">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 page-title m-0">Quản lý khung giờ</h1>
        <a class="btn btn-ball" href="<c:url value='/admin/time-slots/new'/>"><i class="bi bi-plus-lg"></i> Thêm khung giờ</a>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <div class="table-responsive shadow-sm rounded-4">
        <table class="table table-tennis align-middle mb-0">
            <thead><tr><th>#</th><th>Giờ bắt đầu</th><th>Giờ kết thúc</th><th>Thao tác</th></tr></thead>
            <tbody>
            <c:forEach var="s" items="${slots}">
                <tr>
                    <td>${s.id}</td>
                    <td class="fw-semibold">${s.startTime}</td>
                    <td class="fw-semibold">${s.endTime}</td>
                    <td>
                        <div class="d-flex gap-2">
                            <a class="btn btn-sm btn-outline-primary" href="<c:url value='/admin/time-slots/${s.id}/edit'/>">Sửa</a>
                            <form method="post" action="<c:url value='/admin/time-slots/${s.id}/delete'/>" class="m-0"
                                  onsubmit="return confirm('Xóa khung giờ này?');">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button class="btn btn-sm btn-outline-danger" type="submit">Xóa</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty slots}"><tr><td colspan="4" class="text-center text-muted py-4">Chưa có khung giờ nào</td></tr></c:if>
            </tbody>
        </table>
    </div>
    <p class="text-muted small mt-2">Khung giờ không được chồng lấn nhau. Khung giờ đã có đơn đặt sân thì không thể sửa hoặc xóa.</p>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
