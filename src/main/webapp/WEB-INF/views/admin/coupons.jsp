<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Quản lý mã giảm giá — BookHub Admin</title>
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
                <strong>Mã giảm giá</strong>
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
                    <h1 class="admin-page-title">Mã giảm giá (Coupon)</h1>
                    <p class="admin-page-subtitle">Thiết lập chương trình khuyến mãi, điều kiện đơn tối thiểu và giới hạn lượt dùng (QD25).</p>
                </div>
                <a class="admin-btn-primary" href="${pageContext.request.contextPath}/admin/coupons?action=new">+ Thêm mã giảm giá</a>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="bh-alert bh-alert-error"><c:out value="${errorMessage}" /></div>
            </c:if>
            <c:if test="${not empty successMessage}">
                <div class="bh-alert bh-alert-success"><c:out value="${successMessage}" /></div>
            </c:if>

            <c:if test="${not empty confirmDeleteCoupon}">
                <section class="admin-card admin-card-HighlightDelete" aria-label="Xác nhận xóa mã giảm giá">
                    <div class="admin-card-header">
                        <h2 class="admin-card-title">Xác nhận xóa mã CP-<c:out value="${confirmDeleteCoupon.couponId}" /></h2>
                    </div>
                    <div class="admin-card-body">
                        <div class="admin-detail-list">
                            <div class="admin-detail-row">
                                <span class="admin-detail-key">Mô tả chương trình</span>
                                <span class="admin-detail-val"><c:out value="${confirmDeleteCoupon.description}" /></span>
                            </div>
                            <div class="admin-detail-row">
                                <span class="admin-detail-key">Số lượt đã dùng</span>
                                <span class="admin-detail-val"><c:out value="${confirmDeleteCoupon.usedCount}" /></span>
                            </div>
                            <div class="admin-detail-row">
                                <span class="admin-detail-key">Hành động</span>
                                <span class="admin-detail-val">Mục này sẽ bị xóa khỏi danh sách mã giảm giá.</span>
                            </div>
                        </div>
                        <form action="${pageContext.request.contextPath}/admin/coupons" method="post" class="admin-actions-inline" style="margin-top: 16px;">
                            <input type="hidden" name="action" value="delete" />
                            <input type="hidden" name="couponId" value="${confirmDeleteCoupon.couponId}" />
                            <a class="admin-btn-outline" href="${pageContext.request.contextPath}/admin/coupons">Quay lại</a>
                            <button class="admin-btn-soft-danger" type="submit">Xác nhận xóa</button>
                        </form>
                    </div>
                </section>
            </c:if>

            <section class="admin-card">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Danh sách mã giảm giá</h2>
                    <form class="admin-toolbar" action="${pageContext.request.contextPath}/admin/coupons" method="get">
                        <input class="admin-search-input"
                               type="text"
                               name="keyword"
                               value="<c:out value='${keyword}' />"
                               placeholder="Tìm theo mã số hoặc mô tả..." />
                        <button class="admin-btn-outline admin-btn-sm" type="submit">Tìm kiếm</button>
                        <c:if test="${not empty keyword}">
                            <a class="admin-btn-outline admin-btn-sm" href="${pageContext.request.contextPath}/admin/coupons">Xóa lọc</a>
                        </c:if>
                    </form>
                </div>

                <c:choose>
                    <c:when test="${empty coupons}">
                        <p class="admin-empty">Chưa có mã giảm giá nào phù hợp.</p>
                    </c:when>
                    <c:otherwise>
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>Mã định danh</th>
                                <th>Mô tả</th>
                                <th>Loại &amp; Mức giảm</th>
                                <th>Đơn tối thiểu / Giảm tối đa</th>
                                <th>Đã dùng / Giới hạn</th>
                                <th>Ngày hết hạn</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="cp" items="${coupons}">
                                <tr>
                                    <td><strong>CP-<c:out value="${cp.couponId}" /></strong></td>
                                    <td><c:out value="${cp.description}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${cp.discountType == 'PERCENT'}">
                                                <strong><fmt:formatNumber value="${cp.discountValue}" type="number" maxFractionDigits="0" />%</strong>
                                                <span class="admin-cell-sub">PERCENT</span>
                                            </c:when>
                                            <c:otherwise>
                                                <strong><fmt:formatNumber value="${cp.discountValue}" type="number" maxFractionDigits="0" /> ₫</strong>
                                                <span class="admin-cell-sub">FIXED</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <span>Tối thiểu: <fmt:formatNumber value="${cp.minOrderAmount}" type="number" maxFractionDigits="0" /> ₫</span>
                                        <span class="admin-cell-sub">
                                            Tối đa:
                                            <c:choose>
                                                <c:when test="${not empty cp.maxDiscountAmount}">
                                                    <fmt:formatNumber value="${cp.maxDiscountAmount}" type="number" maxFractionDigits="0" /> ₫
                                                </c:when>
                                                <c:otherwise>Không giới hạn</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </td>
                                    <td>
                                        <strong><c:out value="${cp.usedCount}" /></strong> /
                                        <c:choose>
                                            <c:when test="${cp.usageLimit > 0}"><c:out value="${cp.usageLimit}" /></c:when>
                                            <c:otherwise>&infin;</c:otherwise>
                                        </c:choose>
                                        <span class="admin-cell-sub">
                                            Mỗi khách:
                                            <c:choose>
                                                <c:when test="${cp.perUserLimit > 0}"><c:out value="${cp.perUserLimit}" /> lần</c:when>
                                                <c:otherwise>Không giới hạn</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </td>
                                    <td><c:out value="${cp.expireDate}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${cp.expired}">
                                                <span class="admin-badge admin-badge-red">Hết hạn</span>
                                            </c:when>
                                            <c:when test="${cp.usageLimitReached}">
                                                <span class="admin-badge admin-badge-amber">Hết lượt</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="admin-badge admin-badge-green">Đang hiệu lực</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="admin-actions-inline">
                                            <a class="admin-btn-outline admin-btn-sm"
                                               href="${pageContext.request.contextPath}/admin/coupons?action=edit&amp;id=${cp.couponId}">Sửa</a>
                                            <a class="admin-btn-outline admin-btn-sm"
                                               href="${pageContext.request.contextPath}/admin/coupons?action=confirmDelete&amp;id=${cp.couponId}">Xóa</a>
                                        </div>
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
