<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Lịch sử đặt sân - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4">
    <h1 class="h4 page-title mb-3">Lịch sử đặt sân</h1>
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <c:set var="bookingListPath" value="/my-bookings" scope="request"/>
    <jsp:include page="/WEB-INF/views/fragments/booking-filters.jsp"/>
    <p class="text-muted small">Tìm theo mã đơn, tên hoặc mã sân, ngày chơi (YYYY-MM-DD).</p>
    <div class="table-responsive shadow-sm rounded-4">
        <table class="table table-tennis align-middle mb-0">
            <thead>
            <tr><th>Mã</th><th>Sân</th><th>Ngày</th><th>Khung giờ</th><th class="text-end">Giá</th><th>Trạng thái</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="v" items="${bookings}">
                <tr>
                    <td>#${v.booking.id}</td>
                    <td class="fw-semibold"><c:out value="${v.booking.court.name}"/></td>
                    <td>${v.booking.bookingDate}</td>
                    <td>${v.booking.timeSlot.startTime} - ${v.booking.timeSlot.endTime}</td>
                    <td class="text-end"><fmt:formatNumber value="${v.booking.totalPrice}" pattern="#,##0"/> đ</td>
                    <td>
                        <span class="badge badge-status status-${v.expired ? 'EXPIRED' : v.booking.status}">
                            <c:choose>
                                <c:when test="${v.expired}">Hết hạn</c:when>
                                <c:when test="${v.booking.status == 'PENDING'}">Chờ duyệt</c:when>
                                <c:when test="${v.booking.status == 'APPROVED'}">Đã duyệt</c:when>
                                <c:when test="${v.booking.status == 'REJECTED'}">Bị từ chối</c:when>
                                <c:otherwise>Đã hủy</c:otherwise>
                            </c:choose>
                        </span>
                    </td>
                    <td class="text-end">
                        <c:if test="${v.cancellable}">
                            <form method="post" action="<c:url value='/my-bookings/${v.booking.id}/cancel'/>" class="m-0"
                                  onsubmit="return confirm('Hủy đơn này?');">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <button class="btn btn-sm btn-outline-danger" type="submit">Hủy</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty bookings}">
                <tr><td colspan="7" class="text-center text-muted py-4">
                    <c:choose>
                        <c:when test="${not empty q or not empty status}">Không tìm thấy đơn phù hợp.</c:when>
                        <c:otherwise>Bạn chưa có đơn đặt sân nào. <a href="<c:url value='/'/>">Đặt sân ngay</a></c:otherwise>
                    </c:choose>
                </td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <p class="text-muted small mt-2">
        <c:choose>
            <c:when test="${pageContext.request.isUserInRole('CUSTOMER')}">Chỉ có thể hủy đơn chờ duyệt khi còn cách giờ chơi ít nhất 2 tiếng.</c:when>
            <c:otherwise>Chỉ có thể hủy đơn khi còn cách giờ chơi ít nhất 2 tiếng.</c:otherwise>
        </c:choose>
    </p>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
