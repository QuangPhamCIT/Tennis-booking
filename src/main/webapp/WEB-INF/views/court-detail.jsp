<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Đặt sân - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4">
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <a href="<c:url value='/'/>" class="text-decoration-none small"><i class="bi bi-arrow-left"></i> Danh sách sân</a>
    <div class="hero my-3">
        <h1 class="h3 mb-1"><c:out value="${court.name}"/> <small class="opacity-75 fs-6">(<c:out value="${court.code}"/>)</small></h1>
        <p class="mb-1 opacity-75"><c:out value="${court.description}"/></p>
        <span class="badge text-bg-warning fs-6"><fmt:formatNumber value="${court.pricePerHour}" pattern="#,##0"/> đ/giờ</span>
    </div>

    <div class="card mb-4">
        <div class="card-body">
            <form method="get" class="row g-2 align-items-end">
                <div class="col-auto">
                    <label class="form-label fw-semibold" for="date">Chọn ngày</label>
                    <c:choose>
                        <c:when test="${not empty maxDate}">
                            <input type="date" id="date" name="date" class="form-control" value="${date}" min="${today}" max="${maxDate}">
                        </c:when>
                        <c:otherwise>
                            <input type="date" id="date" name="date" class="form-control" value="${date}" min="${today}">
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="col-auto"><button class="btn btn-outline-success" type="submit">Xem khung giờ</button></div>
            </form>
        </div>
    </div>

    <h2 class="h5 page-title mb-3">Khung giờ ngày ${date}</h2>
    <div class="row g-3">
        <c:forEach var="s" items="${slots}">
            <div class="col-6 col-md-4 col-lg-3">
                <form method="post" action="<c:url value='/courts/${court.id}/book'/>" class="m-0"
                      onsubmit="return confirm('Xác nhận đặt sân khung giờ ${s.slot.startTime} - ${s.slot.endTime}?');">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <input type="hidden" name="slotId" value="${s.slot.id}">
                    <input type="hidden" name="date" value="${date}">
                    <button type="submit" class="slot-btn w-100" ${s.available ? '' : 'disabled'}>
                        <i class="bi bi-clock me-1"></i>${s.slot.startTime} - ${s.slot.endTime}
                        <small><c:choose><c:when test="${s.available}">Còn trống</c:when><c:otherwise><c:out value="${s.reason}"/></c:otherwise></c:choose></small>
                    </button>
                </form>
            </div>
        </c:forEach>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
