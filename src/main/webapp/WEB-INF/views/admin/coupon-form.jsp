<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>${formMode == 'edit' ? 'Chỉnh sửa mã giảm giá' : 'Thêm mã giảm giá'} — BookHub Admin</title>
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
                <a href="${pageContext.request.contextPath}/admin/coupons">Mã giảm giá</a>
                <span>/</span>
                <strong><c:out value="${formMode == 'edit' ? 'Chỉnh sửa' : 'Thêm mới'}" /></strong>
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
                    <h1 class="admin-page-title">
                        <c:out value="${formMode == 'edit' ? 'Chỉnh sửa mã giảm giá' : 'Thêm mã giảm giá'}" />
                    </h1>
                    <c:if test="${formMode == 'edit' && not empty coupon}">
                        <p class="admin-page-subtitle">CP-<c:out value="${coupon.couponId}" /> &middot; Đã sử dụng: <c:out value="${coupon.usedCount}" /> lượt</p>
                    </c:if>
                </div>
                <a class="admin-btn-outline" href="${pageContext.request.contextPath}/admin/coupons">Về danh sách</a>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="bh-alert bh-alert-error"><c:out value="${errorMessage}" /></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/admin/coupons" method="post">
                <input type="hidden" name="action" value="${formMode == 'edit' ? 'update' : 'create'}" />
                <c:if test="${formMode == 'edit' && not empty coupon}">
                    <input type="hidden" name="couponId" value="${coupon.couponId}" />
                </c:if>

                <section class="admin-card">
                    <div class="admin-card-header">
                        <h2 class="admin-card-title">Thông tin mã giảm giá</h2>
                    </div>
                    <div class="admin-card-body">
                        <div class="admin-form-grid">
                            <div class="admin-field admin-form-full">
                                <label class="admin-label" for="cpDesc">Mô tả chương trình khuyến mãi *</label>
                                <input class="admin-input"
                                       type="text"
                                       id="cpDesc"
                                       name="description"
                                       value="<c:out value='${coupon.description}' />"
                                       placeholder="Ví dụ: Giảm 15% cho đơn sách từ 200.000 ₫"
                                       maxlength="255"
                                       required />
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpType">Loại giảm giá (discountType) *</label>
                                <select class="admin-select" id="cpType" name="discountType" required>
                                    <option value="PERCENT" ${coupon.discountType == 'PERCENT' ? 'selected' : ''}>PERCENT — Giảm theo phần trăm (%)</option>
                                    <option value="FIXED" ${coupon.discountType == 'FIXED' ? 'selected' : ''}>FIXED — Giảm số tiền cố định (VNĐ)</option>
                                </select>
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpVal">Giá trị giảm (discountValue) *</label>
                                <input class="admin-input"
                                       type="number"
                                       step="0.01"
                                       min="0.01"
                                       id="cpVal"
                                       name="discountValue"
                                       value="<c:out value='${not empty rawDiscountValue ? rawDiscountValue : coupon.discountValue}' />"
                                       placeholder="Ví dụ: 15 hoặc 30000"
                                       required />
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpMinOrder">Đơn hàng tối thiểu (minOrderAmount - VNĐ)</label>
                                <input class="admin-input"
                                       type="number"
                                       step="1000"
                                       min="0"
                                       id="cpMinOrder"
                                       name="minOrderAmount"
                                       value="<c:out value='${not empty rawMinOrderAmount ? rawMinOrderAmount : (not empty coupon.minOrderAmount ? coupon.minOrderAmount : 0)}' />" />
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpMaxDisc">Mức giảm tối đa (maxDiscountAmount - VNĐ)</label>
                                <input class="admin-input"
                                       type="number"
                                       step="1000"
                                       min="0"
                                       id="cpMaxDisc"
                                       name="maxDiscountAmount"
                                       value="<c:out value='${not empty rawMaxDiscountAmount ? rawMaxDiscountAmount : coupon.maxDiscountAmount}' />"
                                       placeholder="Để trống nếu không giới hạn" />
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpUsageLimit">Giới hạn sử dụng tổng (usageLimit)</label>
                                <input class="admin-input"
                                       type="number"
                                       min="0"
                                       id="cpUsageLimit"
                                       name="usageLimit"
                                       value="<c:out value='${not empty rawUsageLimit ? rawUsageLimit : (not empty coupon ? coupon.usageLimit : 0)}' />" />
                                <span class="admin-hint">Nhập 0 nếu không giới hạn tổng số lượt dùng.</span>
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpPerUser">Giới hạn mỗi khách hàng (perUserLimit)</label>
                                <input class="admin-input"
                                       type="number"
                                       min="0"
                                       id="cpPerUser"
                                       name="perUserLimit"
                                       value="<c:out value='${not empty rawPerUserLimit ? rawPerUserLimit : (not empty coupon ? coupon.perUserLimit : 1)}' />" />
                                <span class="admin-hint">Nhập 0 nếu không giới hạn theo từng khách hàng.</span>
                            </div>

                            <div class="admin-field">
                                <label class="admin-label" for="cpExpireDate">Ngày hết hạn (expireDate) *</label>
                                <input class="admin-input"
                                       type="date"
                                       id="cpExpireDate"
                                       name="expireDate"
                                       value="<c:out value='${not empty rawExpireDate ? rawExpireDate : (not empty coupon.expireDate ? coupon.expireDate : todayIso)}' />"
                                       required />
                            </div>
                        </div>
                    </div>
                </section>

                <div class="admin-actions-inline" style="margin-top: 20px;">
                    <button class="admin-btn-primary" type="submit">Lưu</button>
                    <a class="admin-btn-outline" href="${pageContext.request.contextPath}/admin/coupons">Hủy</a>
                </div>
            </form>
        </main>
    </div>
</div>

</body>
</html>
