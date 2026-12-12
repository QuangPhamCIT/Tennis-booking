<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Quản lý sân - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 page-title m-0">Quản lý sân</h1>
        <a class="btn btn-ball" href="<c:url value='/admin/courts/new'/>"><i class="bi bi-plus-lg"></i> Thêm sân</a>
    </div>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <div class="table-responsive shadow-sm rounded-4">
        <table class="table table-tennis align-middle mb-0">
            <thead>
            <tr><th>Mã sân</th><th>Tên sân</th><th>Mô tả</th><th class="text-end">Đơn giá/giờ</th><th>Trạng thái</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
            <c:forEach var="court" items="${courts}">
                <tr>
                    <td><span class="badge text-bg-light border"><c:out value="${court.code}"/></span></td>
                    <td class="fw-semibold"><c:out value="${court.name}"/></td>
                    <td><c:out value="${court.description}"/></td>
                    <td class="text-end"><fmt:formatNumber value="${court.pricePerHour}" pattern="#,##0"/> đ</td>
                    <td>
                        <c:choose>
                            <c:when test="${court.status == 'ACTIVE'}"><span class="badge badge-status status-APPROVED">Hoạt động</span></c:when>
                            <c:otherwise><span class="badge badge-status status-PENDING">Bảo trì</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <div class="d-flex gap-2 flex-wrap">
                            <a class="btn btn-sm btn-outline-primary" href="<c:url value='/admin/courts/${court.id}/edit'/>">Sửa</a>
                            <form method="post" action="<c:url value='/admin/courts/${court.id}/status'/>" class="m-0">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <c:choose>
                                    <c:when test="${court.status == 'ACTIVE'}">
                                        <input type="hidden" name="status" value="MAINTENANCE">
                                        <button class="btn btn-sm btn-outline-warning" type="submit">Bảo trì</button>
                                    </c:when>
                                    <c:otherwise>
                                        <input type="hidden" name="status" value="ACTIVE">
                                        <button class="btn btn-sm btn-outline-success" type="submit">Mở lại</button>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                            <form method="post" action="<c:url value='/admin/courts/${court.id}/delete'/>" class="m-0"
                                  onsubmit="return confirm('Xóa sân này?');">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button class="btn btn-sm btn-outline-danger" type="submit">Xóa</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty courts}"><tr><td colspan="6" class="text-center text-muted py-4">Chưa có sân nào</td></tr></c:if>
            </tbody>
        </table>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
