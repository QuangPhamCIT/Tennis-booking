<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Quản lý đơn - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4">
    <h1 class="h4 page-title mb-3">Quản lý đơn đặt sân</h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <c:set var="bookingListPath" value="/admin/bookings" scope="request"/>
    <jsp:include page="/WEB-INF/views/fragments/booking-filters.jsp"/>
    <p class="text-muted small">Tìm theo mã đơn, tên hoặc mã sân, ngày chơi (YYYY-MM-DD), tên hoặc số điện thoại khách.</p>
    <div class="table-responsive shadow-sm rounded-4">
        <table class="table table-tennis align-middle mb-0">
            <thead>
            <tr><th>Mã đơn</th><th>Khách hàng</th><th>Sân</th><th>Ngày</th><th>Khung giờ</th>
                <th class="text-end">Tổng tiền</th><th>Trạng thái</th><th>Thao tác</th></tr>
            </thead>
            <tbody>
            <c:forEach var="v" items="${bookings}">
                <c:set var="b" value="${v.booking}"/>
                <tr>
                    <td>#${b.id}</td>
                    <td><c:out value="${b.user.fullName}"/><br><small class="text-muted"><c:out value="${b.user.phone}"/></small></td>
                    <td class="fw-semibold"><c:out value="${b.court.name}"/></td>
                    <td>${b.bookingDate}</td>
                    <td>${b.timeSlot.startTime} - ${b.timeSlot.endTime}</td>
                    <td class="text-end"><fmt:formatNumber value="${b.totalPrice}" pattern="#,##0"/> đ</td>
                    <td>
                        <span class="badge badge-status status-${v.expired ? 'EXPIRED' : b.status}">
                            <c:choose>
                                <c:when test="${v.expired}">Hết hạn</c:when>
                                <c:when test="${b.status == 'PENDING'}">Chờ duyệt</c:when>
                                <c:when test="${b.status == 'APPROVED'}">Đã duyệt</c:when>
                                <c:when test="${b.status == 'REJECTED'}">Bị từ chối</c:when>
                                <c:otherwise>Đã hủy</c:otherwise>
                            </c:choose>
                        </span>
                    </td>
                    <td>
                        <c:if test="${b.status == 'PENDING' && !v.expired}">
                            <div class="d-flex gap-2">
                                <form method="post" action="<c:url value='/admin/bookings/${b.id}/approve'/>" class="m-0">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <button class="btn btn-sm btn-success" type="submit"><i class="bi bi-check-lg"></i> Duyệt</button>
                                </form>
                                <form method="post" action="<c:url value='/admin/bookings/${b.id}/reject'/>" class="m-0">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <button class="btn btn-sm btn-outline-danger" type="submit"><i class="bi bi-x-lg"></i> Từ chối</button>
                                </form>
                            </div>
                        </c:if>
                        <c:if test="${b.status == 'APPROVED' || b.status == 'REJECTED'}">
                            <form method="post" action="<c:url value='/admin/bookings/${b.id}/undo'/>" class="m-0">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button class="btn btn-sm btn-outline-primary" type="submit">Hoàn tác</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty bookings}"><tr><td colspan="8" class="text-center text-muted py-4">Không tìm thấy đơn phù hợp.</td></tr></c:if>
            </tbody>
        </table>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
