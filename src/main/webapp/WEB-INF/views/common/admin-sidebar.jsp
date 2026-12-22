<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="sharedAdminSidebarLoaded" value="true" scope="request" />
<c:set var="currentUri" value="${pageContext.request.requestURI}" />
<aside class="admin-sidebar" aria-label="Điều hướng quản trị">
    <a class="admin-brand" href="${pageContext.request.contextPath}/admin/dashboard">
        <span class="admin-brand-badge">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-brand-book.svg" width="20" height="20" alt="" />
        </span>
        <span>
            <span class="admin-brand-name">BookHub</span>
            <span class="admin-brand-sub">Quản trị cửa hàng</span>
        </span>
    </a>

    <div class="admin-sidebar-divider"></div>

    <nav class="admin-nav">
        <a class="admin-nav-link ${fn:contains(currentUri, 'dashboard') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/dashboard">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-nav-grid.svg" width="18" height="18" alt="" />
            <span>Tổng quan</span>
        </a>

        <a class="admin-nav-link ${fn:contains(currentUri, '/order') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/orders">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-nav-order.svg" width="18" height="18" alt="" />
            <span>Quản lý đơn hàng</span>
            <c:if test="${not empty metrics && metrics.pendingOrdersCount > 0}">
                <span class="admin-nav-count"><c:out value="${metrics.pendingOrdersCount}" /></span>
            </c:if>
        </a>

        <a class="admin-nav-link ${fn:contains(currentUri, '/book') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/books">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-nav-book.svg" width="18" height="18" alt="" />
            <span>Quản lý sách</span>
        </a>

        <span class="admin-nav-section-label">Danh mục</span>
        <a class="admin-nav-sublink ${fn:contains(currentUri, 'categor') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/categories">Thể loại</a>
        <a class="admin-nav-sublink ${fn:contains(currentUri, 'author') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/authors">Tác giả</a>
        <a class="admin-nav-sublink ${fn:contains(currentUri, 'publisher') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/publishers">Nhà xuất bản</a>

        <span class="admin-nav-section-label">Vận hành &amp; Báo cáo</span>
        <a class="admin-nav-link ${fn:contains(currentUri, 'coupon') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/coupons">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-nav-tag.svg" width="18" height="18" alt="" />
            <span>Mã giảm giá</span>
        </a>

        <a class="admin-nav-link ${fn:contains(currentUri, 'payment') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/payments">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-wallet.svg" width="18" height="18" alt="" />
            <span>Thanh toán</span>
        </a>

        <a class="admin-nav-link ${fn:contains(currentUri, 'customer') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/customers">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-user.svg" width="18" height="18" alt="" />
            <span>Khách hàng</span>
        </a>

        <a class="admin-nav-link ${fn:contains(currentUri, 'report') ? 'active' : ''}"
           href="${pageContext.request.contextPath}/admin/reports">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-cal.svg" width="18" height="18" alt="" />
            <span>Báo cáo thống kê</span>
        </a>
    </nav>
</aside>
