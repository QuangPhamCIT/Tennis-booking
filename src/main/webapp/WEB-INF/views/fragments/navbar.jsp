<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-expand-lg navbar-dark navbar-tennis sticky-top">
    <div class="container">
        <a class="navbar-brand" href="<c:url value='/'/>"><i class="bi bi-circle-fill ball-icon me-2"></i>Tennis Booking</a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
                aria-controls="mainNav" aria-expanded="false" aria-label="Menu">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="mainNav">
            <ul class="navbar-nav me-auto">
                <li class="nav-item"><a class="nav-link" href="<c:url value='/'/>"><i class="bi bi-grid-3x3-gap me-1"></i>Danh sách sân</a></li>
                <li class="nav-item"><a class="nav-link" href="<c:url value='/my-bookings'/>"><i class="bi bi-calendar-check me-1"></i>Lịch sử đặt sân</a></li>
                <c:if test="${pageContext.request.isUserInRole('ADMIN')}">
                    <li class="nav-item"><a class="nav-link" href="<c:url value='/admin/courts'/>"><i class="bi bi-gear me-1"></i>Quản lý sân</a></li>
                    <li class="nav-item"><a class="nav-link" href="<c:url value='/admin/time-slots'/>"><i class="bi bi-clock me-1"></i>Khung giờ</a></li>
                    <li class="nav-item"><a class="nav-link" href="<c:url value='/admin/bookings'/>"><i class="bi bi-clipboard-check me-1"></i>Quản lý đơn</a></li>
                </c:if>
            </ul>
            <form method="post" action="<c:url value='/logout'/>" class="d-flex align-items-center gap-3 m-0">
                <a class="text-white text-decoration-none" href="<c:url value='/profile'/>"><i class="bi bi-person-circle me-1"></i><c:out value="${pageContext.request.userPrincipal.name}"/></a>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button class="btn btn-ball btn-sm" type="submit">Đăng xuất</button>
            </form>
        </div>
    </div>
</nav>
