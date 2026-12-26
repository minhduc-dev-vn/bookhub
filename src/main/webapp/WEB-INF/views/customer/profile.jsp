<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Thông tin tài khoản — BookHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer.css" type="text/css" />
</head>
<body>

<jsp:include page="/WEB-INF/views/common/header.jsp" />

<main class="bh-container">
    <nav class="bh-breadcrumb" aria-label="Breadcrumb">
        <a href="${pageContext.request.contextPath}/">Trang chủ</a>
        <span>&nbsp;&nbsp;/&nbsp;&nbsp;</span>
        <span>Thông tin cá nhân</span>
    </nav>

    <div class="bh-profile-layout">
        <aside class="bh-profile-sidebar-card">
            <div class="bh-profile-avatar">
                <c:out value="${fn:substring(profileUser.fullName, 0, 1)}" />
            </div>
            <p class="bh-profile-name"><c:out value="${profileUser.fullName}" /></p>
            <span class="bh-profile-role"><c:out value="${profileUser.role}" /></span>

            <ul class="bh-profile-menu">

                <li>
                    <a class="active"
                       href="${pageContext.request.contextPath}/profile">
                        Hồ sơ cá nhân &amp; Bảo mật
                    </a>
                </li>

                <c:if test="${profileUser.role == 'CUSTOMER'}">

                    <li>
                        <a href="${pageContext.request.contextPath}/orders">
                            Lịch sử đơn hàng
                        </a>
                    </li>

                    <li>
                        <a href="${pageContext.request.contextPath}/cart">
                            Giỏ hàng của tôi
                        </a>
                    </li>

                </c:if>

                <c:if test="${profileUser.role == 'ADMIN'}">

                    <li>
                        <a href="${pageContext.request.contextPath}/admin/dashboard">
                            Chuyển sang trang Quản trị
                        </a>
                    </li>

                </c:if>

                <li>
                    <a href="${pageContext.request.contextPath}/logout">
                        Đăng xuất tài khoản
                    </a>
                </li>

            </ul>
        </aside>

        <div class="bh-profile-stack">
            <section class="bh-profile-panel">
                <h1 class="bh-panel-title">Thông tin cá nhân</h1>
                <p class="bh-panel-desc">Quản lý và cập nhật thông tin thuộc tài khoản của bạn (QD05).</p>

                <c:if test="${not empty errorMessage}">
                    <div class="bh-alert bh-alert-error"><c:out value="${errorMessage}" /></div>
                </c:if>
                <c:if test="${not empty successMessage}">
                    <div class="bh-alert bh-alert-success"><c:out value="${successMessage}" /></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/profile" method="post">
                    <input type="hidden" name="action" value="updateInfo" />
                    <div class="bh-field-list">
                        <div class="bh-form-row-2">
                            <div class="bh-field">
                                <label class="bh-label" for="pUsername">Tên đăng nhập</label>
                                <input class="bh-input"
                                       type="text"
                                       id="pUsername"
                                       value="<c:out value='${profileUser.username}' />"
                                       readonly />
                            </div>
                            <div class="bh-field">
                                <label class="bh-label" for="pPhone">Số điện thoại</label>
                                <input class="bh-input"
                                       type="text"
                                       id="pPhone"
                                       name="phone"
                                       value="<c:out value='${profileUser.phone}' />"
                                       placeholder="Chưa cập nhật"
                                       maxlength="20" />
                            </div>
                        </div>

                        <div class="bh-form-row-2">
                            <div class="bh-field">
                                <label class="bh-label" for="pFullName">Họ và tên</label>
                                <input class="bh-input"
                                       type="text"
                                       id="pFullName"
                                       name="fullName"
                                       value="<c:out value='${profileUser.fullName}' />"
                                       maxlength="100"
                                       required />
                            </div>
                            <div class="bh-field">
                                <label class="bh-label" for="pEmail">Email</label>
                                <input class="bh-input"
                                       type="email"
                                       id="pEmail"
                                       name="email"
                                       value="<c:out value='${profileUser.email}' />"
                                       maxlength="100"
                                       required />
                            </div>
                        </div>
                    </div>

                    <div style="margin-top: 18px; max-width: 220px;">
                        <button class="bh-btn-primary-lg" type="submit">LƯU THAY ĐỔI</button>
                    </div>
                </form>
            </section>

            <section class="bh-profile-panel">
                <h2 class="bh-panel-title">Đổi mật khẩu</h2>
                <p class="bh-panel-desc">Mật khẩu mới tối thiểu 8 ký tự và được bảo mật bằng SHA-256 + Salt 32-byte.</p>

                <form action="${pageContext.request.contextPath}/profile" method="post">
                    <input type="hidden" name="action" value="changePassword" />
                    <div class="bh-field-list">
                        <div class="bh-field">
                            <label class="bh-label" for="currentPassword">Mật khẩu hiện tại</label>
                            <input class="bh-input" type="password" id="currentPassword" name="currentPassword" maxlength="100" required />
                        </div>
                        <div class="bh-form-row-2">
                            <div class="bh-field">
                                <label class="bh-label" for="newPassword">Mật khẩu mới</label>
                                <input class="bh-input" type="password" id="newPassword" name="newPassword" placeholder="Tối thiểu 8 ký tự" maxlength="100" required />
                            </div>
                            <div class="bh-field">
                                <label class="bh-label" for="confirmNewPassword">Xác nhận mật khẩu mới</label>
                                <input class="bh-input" type="password" id="confirmNewPassword" name="confirmPassword" placeholder="Nhập lại mật khẩu mới" maxlength="100" required />
                            </div>
                        </div>
                    </div>
                    <div style="margin-top: 18px; max-width: 220px;">
                        <button class="bh-btn-outline-lg" type="submit">CẬP NHẬT MẬT KHẨU</button>
                    </div>
                </form>
            </section>

            <c:if test="${profileUser.role == 'CUSTOMER'}">

                <section class="bh-profile-panel">
                                <h2 class="bh-panel-title">Mã giảm giá khả dụng &amp; Kiểm tra mức giảm (QD07)</h2>
                                <p class="bh-panel-desc">Chọn hoặc nhập mã định danh Coupon để kiểm tra trước số tiền được giảm khi đặt hàng.</p>

                                <c:if test="${not empty couponErrorMessage}">
                                    <div class="bh-alert bh-alert-error"><c:out value="${couponErrorMessage}" /></div>
                                </c:if>
                                <c:if test="${not empty couponSuccessMessage}">
                                    <div class="bh-alert bh-alert-success"><c:out value="${couponSuccessMessage}" /></div>
                                </c:if>

                                <c:if test="${not empty sessionScope.appliedCouponResult}">
                                    <div class="bh-alert bh-alert-success">
                                        Đang chọn mã <strong>CP-<c:out value="${sessionScope.appliedCouponResult.coupon.couponId}" /></strong>:
                                        Đơn tạm tính <strong><fmt:formatNumber value="${sessionScope.appliedCouponResult.orderTotal}" type="number" maxFractionDigits="0" /> ₫</strong>
                                        &rarr; Giảm <strong><fmt:formatNumber value="${sessionScope.appliedCouponResult.discountAmount}" type="number" maxFractionDigits="0" /> ₫</strong>
                                        &rarr; Còn thanh toán <strong><fmt:formatNumber value="${sessionScope.appliedCouponResult.finalAmount}" type="number" maxFractionDigits="0" /> ₫</strong>.
                                    </div>
                                </c:if>

                                <form action="${pageContext.request.contextPath}/coupon" method="post">
                                    <input type="hidden" name="action" value="apply" />
                                    <input type="hidden" name="returnUrl" value="/profile" />
                                    <div class="bh-form-row-2">
                                        <div class="bh-field">
                                            <label class="bh-label" for="testCouponId">Mã Coupon (ví dụ: 1 hoặc CP-1)</label>
                                            <input class="bh-input" type="text" id="testCouponId" name="couponId" placeholder="Nhập mã định danh Coupon" required />
                                        </div>
                                        <div class="bh-field">
                                            <label class="bh-label" for="testOrderTotal">Tổng tiền hàng dự kiến (VNĐ)</label>
                                            <input class="bh-input" type="number" id="testOrderTotal" name="orderTotal" min="1000" step="1000" value="300000" required />
                                        </div>
                                    </div>
                                    <div style="margin-top: 14px;">
                                        <button class="bh-btn-action" type="submit">Áp dụng thử mã giảm giá</button>
                                    </div>
                                </form>

                                <c:if test="${not empty sessionScope.appliedCoupon}">
                                    <form action="${pageContext.request.contextPath}/coupon" method="post" style="margin-top: 10px;">
                                        <input type="hidden" name="action" value="remove" />
                                        <input type="hidden" name="returnUrl" value="/profile" />
                                        <button class="bh-btn-action-outline" type="submit">Gỡ mã đang chọn</button>
                                    </form>
                                </c:if>

                                <c:choose>
                                    <c:when test="${empty availableCoupons}">
                                        <p class="bh-hint-text" style="margin-top: 16px;">Hiện chưa có mã giảm giá nào đang mở.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="bh-coupon-grid">
                                            <c:forEach var="cp" items="${availableCoupons}">
                                                <article class="bh-coupon-ticket">
                                                    <span class="bh-coupon-code-badge">CP-<c:out value="${cp.couponId}" /></span>
                                                    <strong><c:out value="${cp.description}" /></strong>
                                                    <span class="bh-hint-text">
                                                        Mức giảm:
                                                        <c:choose>
                                                            <c:when test="${cp.discountType == 'PERCENT'}">
                                                                <fmt:formatNumber value="${cp.discountValue}" type="number" maxFractionDigits="0" />%
                                                            </c:when>
                                                            <c:otherwise>
                                                                <fmt:formatNumber value="${cp.discountValue}" type="number" maxFractionDigits="0" /> ₫
                                                            </c:otherwise>
                                                        </c:choose>
                                                        | Đơn tối thiểu: <fmt:formatNumber value="${cp.minOrderAmount}" type="number" maxFractionDigits="0" /> ₫
                                                    </span>
                                                    <span class="bh-hint-text">Hạn dùng: <c:out value="${cp.expireDate}" /></span>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </section>
            </c:if>
        </div>
    </div>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />

</body>
</html>
