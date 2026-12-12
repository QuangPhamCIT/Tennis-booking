<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
    <ul class="nav nav-pills gap-1">
        <c:url var="allUrl" value="${bookingListPath}">
            <c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if>
        </c:url>
        <li class="nav-item"><a class="nav-link ${empty status ? 'active' : ''}" href="<c:out value='${allUrl}'/>">Tất cả</a></li>
        <c:forEach var="filter" items="${fn:split('PENDING,EXPIRED,APPROVED,REJECTED,CANCELLED', ',')}">
            <c:url var="filterUrl" value="${bookingListPath}">
                <c:param name="status" value="${filter}"/>
                <c:if test="${not empty q}"><c:param name="q" value="${q}"/></c:if>
            </c:url>
            <li class="nav-item">
                <a class="nav-link ${status == filter ? 'active' : ''}" href="<c:out value='${filterUrl}'/>">
                    <c:choose>
                        <c:when test="${filter == 'PENDING'}">Chờ duyệt</c:when>
                        <c:when test="${filter == 'EXPIRED'}">Hết hạn</c:when>
                        <c:when test="${filter == 'APPROVED'}">Đã duyệt</c:when>
                        <c:when test="${filter == 'REJECTED'}">Bị từ chối</c:when>
                        <c:otherwise>Đã hủy</c:otherwise>
                    </c:choose>
                </a>
            </li>
        </c:forEach>
    </ul>
    <form method="get" action="<c:url value='${bookingListPath}'/>" class="d-flex gap-2" role="search">
        <c:if test="${not empty status}"><input type="hidden" name="status" value="<c:out value='${status}'/>"></c:if>
        <label class="visually-hidden" for="bookingSearch">Tìm kiếm đơn</label>
        <input type="search" id="bookingSearch" name="q" class="form-control" value="<c:out value='${q}'/>"
               placeholder="Tìm kiếm đơn">
        <button type="submit" class="btn btn-outline-success">Tìm</button>
    </form>
</div>
