<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Báo cáo thống kê kinh doanh — BookHub Admin</title>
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
                <strong>Báo cáo thống kê</strong>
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
                <div>
                    <h1 class="admin-page-title">Thống kê &amp; Báo cáo kinh doanh</h1>
                    <p class="admin-page-subtitle">
                        Doanh thu thực tế chỉ tổng hợp từ đơn hàng không bị hủy và có trạng thái thanh toán COMPLETED (QD14, QD23).
                    </p>
                </div>

                <c:url var="excelExportUrl" value="/admin/reports">
                    <c:param name="fromDate" value="${fromDate}" />
                    <c:param name="toDate" value="${toDate}" />
                    <c:param name="export" value="excel" />
                </c:url>
                <c:url var="pdfExportUrl" value="/admin/reports">
                    <c:param name="fromDate" value="${fromDate}" />
                    <c:param name="toDate" value="${toDate}" />
                    <c:param name="export" value="pdf" />
                </c:url>

                <div class="admin-actions-inline">
                    <a class="admin-btn-outline" href="${excelExportUrl}">Xuất Excel (.xls)</a>
                    <a class="admin-btn-primary" href="${pdfExportUrl}">Xuất PDF (.pdf)</a>
                </div>
            </div>

            <section class="admin-card">
                <div class="admin-card-body">
                    <form class="admin-toolbar" action="${pageContext.request.contextPath}/admin/reports" method="get">
                        <label class="admin-label" for="rFrom">Từ ngày:</label>
                        <input class="admin-search-input" style="min-width: 170px;" type="date" id="rFrom" name="fromDate" value="<c:out value='${fromDate}' />" required />
                        <label class="admin-label" for="rTo">Đến ngày:</label>
                        <input class="admin-search-input" style="min-width: 170px;" type="date" id="rTo" name="toDate" value="<c:out value='${toDate}' />" required />
                        <button class="admin-btn-primary" type="submit">Lọc báo cáo</button>
                    </form>
                </div>
            </section>

            <section class="admin-kpi-grid-4" aria-label="Tổng hợp chỉ số kỳ báo cáo">
                <article class="admin-kpi-card highlight">
                    <p class="admin-kpi-label">Doanh thu thực tế (QD14)</p>
                    <p class="admin-kpi-value">
                        <fmt:formatNumber value="${report.actualRevenue}" type="number" maxFractionDigits="0" /> ₫
                    </p>
                    <p class="admin-kpi-note">Từ <c:out value="${report.paidCompletedOrders}" /> đơn thanh toán COMPLETED</p>
                </article>

                <article class="admin-kpi-card">
                    <p class="admin-kpi-label">Tổng đơn hàng trong kỳ</p>
                    <p class="admin-kpi-value"><c:out value="${report.totalOrders}" /></p>
                    <p class="admin-kpi-note">
                        Hoàn thành: <c:out value="${report.completedOrders}" />
                        &middot; Đã hủy: <c:out value="${report.cancelledOrders}" />
                    </p>
                </article>

                <article class="admin-kpi-card">
                    <p class="admin-kpi-label">Tình hình sách &amp; Tồn kho</p>
                    <p class="admin-kpi-value"><c:out value="${report.totalBooks}" /> đầu sách</p>
                    <p class="admin-kpi-note">
                        Tổng tồn: <c:out value="${report.totalStockUnits}" /> cuốn
                        &middot; Cảnh báo (&le; 5): <c:out value="${report.lowStockBooksCount}" />
                    </p>
                </article>

                <article class="admin-kpi-card">
                    <p class="admin-kpi-label">Tổng số khách hàng</p>
                    <p class="admin-kpi-value"><c:out value="${report.totalCustomers}" /></p>
                    <p class="admin-kpi-note">Đơn chờ xác nhận: <c:out value="${report.pendingOrders}" /></p>
                </article>
            </section>

            <section class="admin-card" aria-label="Chi tiết doanh thu theo ngày">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Bảng tổng hợp doanh thu theo ngày</h2>
                    <span class="admin-card-meta">Kỳ: <c:out value="${fromDate}" /> &rarr; <c:out value="${toDate}" /></span>
                </div>
                <c:choose>
                    <c:when test="${empty report.dailyRows}">
                        <p class="admin-empty">Chưa có dữ liệu đơn hàng phát sinh trong khoảng thời gian đã chọn.</p>
                    </c:when>
                    <c:otherwise>
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>Ngày</th>
                                <th>Tổng số đơn</th>
                                <th>Đơn đã thu tiền hợp lệ</th>
                                <th>Đơn đã hủy</th>
                                <th>Doanh thu thực tế</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="row" items="${report.dailyRows}">
                                <tr>
                                    <td><strong><c:out value="${row.reportDate}" /></strong></td>
                                    <td><c:out value="${row.totalOrders}" /></td>
                                    <td><c:out value="${row.completedPaidOrders}" /></td>
                                    <td><c:out value="${row.cancelledOrders}" /></td>
                                    <td><strong><fmt:formatNumber value="${row.actualRevenue}" type="number" maxFractionDigits="0" /> ₫</strong></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="admin-card" aria-label="Danh sách tồn kho cần chú ý">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Thống kê đầu sách sắp hết / hết hàng (&le; 5 cuốn)</h2>
                </div>
                <c:choose>
                    <c:when test="${empty report.lowStockBooks}">
                        <p class="admin-empty">Tất cả đầu sách đều có số lượng tồn kho an toàn (&gt; 5 cuốn) hoặc chưa có dữ liệu sách.</p>
                    </c:when>
                    <c:otherwise>
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>Mã sách</th>
                                <th>ISBN</th>
                                <th>Tên sách</th>
                                <th>Giá bán</th>
                                <th>Số lượng tồn</th>
                                <th>Tình trạng</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="bk" items="${report.lowStockBooks}">
                                <tr>
                                    <td><strong>BK-<c:out value="${bk.bookId}" /></strong></td>
                                    <td><c:out value="${bk.isbn}" /></td>
                                    <td><c:out value="${bk.title}" /></td>
                                    <td><fmt:formatNumber value="${bk.price}" type="number" maxFractionDigits="0" /> ₫</td>
                                    <td><strong><c:out value="${bk.stockQuantity}" /></strong></td>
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
