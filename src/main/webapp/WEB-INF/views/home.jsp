<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Danh sách sân - Tennis Booking</title>
    <jsp:include page="/WEB-INF/views/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/WEB-INF/views/fragments/navbar.jsp"/>
<main class="container py-4">
    <jsp:include page="/WEB-INF/views/fragments/flash.jsp"/>
    <div class="hero mb-4">
        <h1 class="h2 mb-2">Đặt sân tennis nhanh chóng</h1>
        <p class="mb-0 opacity-75">Chọn sân, chọn ngày và khung giờ phù hợp. Đơn sẽ được quản lý duyệt trong thời gian sớm nhất.</p>
    </div>
    <h2 class="h4 page-title mb-3">Sân đang hoạt động</h2>
    <c:if test="${empty courts}"><div class="alert alert-light border">Hiện chưa có sân nào hoạt động.</div></c:if>
    <div class="row g-4">
        <c:forEach var="c" items="${courts}">
            <div class="col-md-6 col-lg-4">
                <div class="card court-card h-100">
                    <div class="court-banner"><i class="bi bi-trophy-fill"></i></div>
                    <div class="card-body d-flex flex-column">
                        <h5 class="card-title fw-bold"><c:out value="${c.name}"/> <small class="text-muted fw-normal">(<c:out value="${c.code}"/>)</small></h5>
                        <p class="card-text text-muted flex-grow-1"><c:out value="${c.description}"/></p>
                        <div class="d-flex justify-content-between align-items-center">
                            <span class="price"><fmt:formatNumber value="${c.pricePerHour}" pattern="#,##0"/> đ<small class="text-muted fw-normal">/giờ</small></span>
                            <a class="btn btn-success" href="<c:url value='/courts/${c.id}'/>">Đặt sân <i class="bi bi-arrow-right"></i></a>
                        </div>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>
</main>
<jsp:include page="/WEB-INF/views/fragments/footer.jsp"/>
</body>
</html>
