<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Tổng quan quản trị — BookHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css" type="text/css" />
</head>
<body>

<div class="admin-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <div class="admin-main">
        <header class="admin-topbar">
            <div class="admin-breadcrumb">
                <span>Quản trị</span>
                <span>/</span>
                <strong>Tổng quan</strong>
            </div>
            <div class="admin-user-bar">
                <div class="admin-user-pill">
                    <span class="admin-avatar">
                        <c:out value="${not empty sessionScope.currentUser ? fn:substring(sessionScope.currentUser.fullName, 0, 1) : 'A'}" />
                    </span>
                    <span class="admin-user-name">
                        <c:out value="${not empty sessionScope.currentUser ? sessionScope.currentUser.fullName : 'Admin'}" />
                    </span>
                </div>
                <a class="admin-btn-outline admin-btn-sm" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
            </div>
        </header>

        <main class="admin-content">
            <div class="admin-page-header">
                <h1 class="admin-page-title">Tổng quan</h1>
                <div class="admin-actions-inline">
                    <span class="admin-date-badge">
                        <img src="${pageContext.request.contextPath}/assets/icons/icon-cal.svg" width="16" height="16" alt="" />
                        <span><c:out value="${todayFormatted}" /></span>
                    </span>
                    <a class="admin-btn-outline" href="${pageContext.request.contextPath}/admin/reports">Xem báo cáo chi tiết</a>
                </div>
            </div>

            <section class="admin-kpi-grid" aria-label="Chỉ số vận hành">
                <article class="admin-kpi-card highlight">
                    <div class="admin-kpi-top">
                        <div class="admin-kpi-icon">
                            <img src="${pageContext.request.contextPath}/assets/icons/icon-clock.svg" width="20" height="20" alt="" />
                        </div>
                        <div>
                            <p class="admin-kpi-label">Đơn chờ xác nhận</p>
                            <p class="admin-kpi-value"><c:out value="${metrics.pendingOrdersCount}" /></p>
                        </div>
                    </div>
                    <p class="admin-kpi-note">Đơn hàng cần xử lý</p>
                    <a class="admin-kpi-link" href="${pageContext.request.contextPath}/admin/orders?status=PENDING">
                        <span>Xem đơn chờ xác nhận</span>
                        <img src="${pageContext.request.contextPath}/assets/icons/icon-arrow-right.svg" width="14" height="14" alt="" />
                    </a>
                </article>

                <article class="admin-kpi-card">
                    <div class="admin-kpi-top">
                        <div class="admin-kpi-icon">
                            <img src="${pageContext.request.contextPath}/assets/icons/icon-stat-order.svg" width="20" height="20" alt="" />
                        </div>
                        <div>
                            <p class="admin-kpi-label">Đơn mới hôm nay</p>
                            <p class="admin-kpi-value"><c:out value="${metrics.todayOrdersCount}" /></p>
                        </div>
                    </div>
                    <p class="admin-kpi-note">
                        Khách hàng đã đăng ký: <strong><c:out value="${metrics.totalCustomersCount}" /></strong>
                        | Coupon đang mở: <strong><c:out value="${metrics.activeCouponsCount}" /></strong>
                    </p>
                    <a class="admin-kpi-link" href="${pageContext.request.contextPath}/admin/customers">
                        <span>Quản lý khách hàng</span>
                        <img src="${pageContext.request.contextPath}/assets/icons/icon-arrow-right.svg" width="14" height="14" alt="" />
                    </a>
                </article>

                <article class="admin-kpi-card">
                    <div class="admin-kpi-top">
                        <div class="admin-kpi-icon">
                            <img src="${pageContext.request.contextPath}/assets/icons/icon-wallet.svg" width="20" height="20" alt="" />
                        </div>
                        <div>
                            <p class="admin-kpi-label">Tiền sách đã thu hôm nay</p>
                            <p class="admin-kpi-value">
                                <fmt:formatNumber value="${metrics.todayRevenue}" type="number" maxFractionDigits="0" /> ₫
                            </p>
                        </div>
                    </div>
                    <p class="admin-kpi-note">Đơn không hủy có thanh toán COMPLETED (QD14).</p>
                    <a class="admin-kpi-link" href="${pageContext.request.contextPath}/admin/reports">
                        <span>Thống kê &amp; Xuất báo cáo</span>
                        <img src="${pageContext.request.contextPath}/assets/icons/icon-arrow-right.svg" width="14" height="14" alt="" />
                    </a>
                </article>
            </section>

            <section class="admin-card" aria-label="Đơn hàng gần đây">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Đơn hàng gần đây</h2>
                    <a class="admin-btn-outline admin-btn-sm" href="${pageContext.request.contextPath}/admin/orders">Tất cả đơn hàng</a>
                </div>
                <c:choose>
                    <c:when test="${empty metrics.recentOrders}">
                        <p class="admin-empty">Chưa có đơn hàng nào được ghi nhận trên hệ thống.</p>
                    </c:when>
                    <c:otherwise>
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>Mã đơn</th>
                                <th>Khách hàng</th>
                                <th>Thời gian đặt</th>
                                <th>Tổng tiền</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="ord" items="${metrics.recentOrders}">
                                <tr>
                                    <td><strong>#BH-<c:out value="${ord.orderId}" /></strong></td>
                                    <td><c:out value="${ord.customerName}" /></td>
                                    <td><c:out value="${ord.orderTimeFormatted}" /></td>
                                    <td><strong><fmt:formatNumber value="${ord.totalAmount}" type="number" maxFractionDigits="0" /> ₫</strong></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${ord.status == 'PENDING'}">
                                                <span class="admin-badge admin-badge-amber">Chờ xác nhận</span>
                                            </c:when>
                                            <c:when test="${ord.status == 'COMPLETED'}">
                                                <span class="admin-badge admin-badge-green">Hoàn thành</span>
                                            </c:when>
                                            <c:when test="${ord.status == 'CANCELLED'}">
                                                <span class="admin-badge admin-badge-red">Đã hủy</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="admin-badge admin-badge-blue"><c:out value="${ord.status}" /></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <a class="admin-btn-outline admin-btn-sm"
                                           href="${pageContext.request.contextPath}/admin/orders?action=detail&amp;id=${ord.orderId}">
                                            Xem chi tiết
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="admin-card" aria-label="Cảnh báo tồn kho">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Cảnh báo tồn kho</h2>
                    <span class="admin-card-meta">
                        <img src="${pageContext.request.contextPath}/assets/icons/icon-box.svg" width="16" height="16" alt="" />
                        <span>Tồn kho &le; 5 cuốn</span>
                    </span>
                </div>
                <c:choose>
                    <c:when test="${empty metrics.lowStockBooks}">
                        <p class="admin-empty">Hiện không có đầu sách nào ở mức cảnh báo tồn kho (&le; 5 cuốn).</p>
                    </c:when>
                    <c:otherwise>
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>Tên sách</th>
                                <th>Tồn hiện tại</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="bk" items="${metrics.lowStockBooks}">
                                <tr>
                                    <td>
                                        <strong><c:out value="${bk.title}" /></strong>
                                        <span class="admin-cell-sub">BK-<c:out value="${bk.bookId}" /> &middot; ISBN: <c:out value="${bk.isbn}" /></span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${bk.stockQuantity == 0}">
                                                <strong style="color: #c8202b;">0 cuốn</strong>
                                            </c:when>
                                            <c:otherwise>
                                                <strong><c:out value="${bk.stockQuantity}" /> cuốn</strong>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${bk.stockQuantity == 0}">
                                                <span class="admin-badge admin-badge-red">Hết hàng</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="admin-badge admin-badge-amber">Sắp hết</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <a class="admin-btn-outline admin-btn-sm"
                                           href="${pageContext.request.contextPath}/admin/stock?action=edit&amp;bookId=${bk.bookId}">

                                            Cập nhật tồn

                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>
    </div>
</div>

</body>
</html>
