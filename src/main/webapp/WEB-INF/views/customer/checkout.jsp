<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Xác nhận thanh toán - BookHub</title>
    <link rel="stylesheet" href="${ctx}/assets/css/common.css">
    <link rel="stylesheet" href="${ctx}/assets/css/customer.css">
    <link rel="stylesheet" href="${ctx}/assets/css/checkout.css">
</head>
<body>

    <jsp:include page="/WEB-INF/views/common/header.jsp"/>

    <main class="checkout-page">
        <div class="checkout-container">

            <!-- Tiêu đề -->
            <div class="checkout-header">
                <div class="checkout-title-group">
                    <h1>Xác nhận thanh toán</h1>
                    <c:if test="${not empty requestScope.cart and not empty requestScope.cart.cartItems}">
                        <span class="checkout-count">${fn:length(requestScope.cart.cartItems)} đầu sách</span>
                    </c:if>
                </div>
                <c:if test="${not empty appliedCoupon}">
			        <input type="hidden" name="appliedCouponId" value="${appliedCoupon.couponId}">
			    </c:if>
                <a href="${ctx}/cart" class="checkout-back-link">← Quay lại giỏ hàng</a>
            </div>

            <!-- Thông báo lỗi (chỉ hiện khi doPost validate lỗi và forward lại) -->
            <c:if test="${not empty requestScope.errorMessage}">
                <div class="checkout-alert checkout-alert-error" role="alert">
                    <c:out value="${requestScope.errorMessage}" />
                </div>
            </c:if>

            <c:choose>
                <c:when test="${empty requestScope.cart or empty requestScope.cart.cartItems}">
                    <div class="checkout-empty">
                        <div class="checkout-empty-icon">🛒</div>
                        <h2>Giỏ hàng đang trống</h2>
                        <p>Bạn chưa có sản phẩm nào để tiến hành thanh toán.</p>
                        <a href="${ctx}/books" class="checkout-btn-primary">Tiếp tục mua sắm</a>
                    </div>
                </c:when>

                <c:otherwise>
                    <%-- 1. Tính tạm tính, tổng số lượng và tồn kho từ requestScope.cart --%>
                    <c:set var="subtotal" value="0" />
                    <c:set var="totalQuantity" value="0" />
                    <c:set var="hasStockError" value="false" />

                    <c:forEach var="item" items="${requestScope.cart.cartItems}">
                        <c:set var="subtotal" value="${subtotal + (item.book.price * item.quantity)}" />
                        <c:set var="totalQuantity" value="${totalQuantity + item.quantity}" />
                        <c:if test="${item.book.stockQuantity <= 0 or item.quantity > item.book.stockQuantity}">
                            <c:set var="hasStockError" value="true" />
                        </c:if>
                    </c:forEach>

                    <%-- 2. Tính giảm giá trực tiếp từ requestScope.coupon --%>
                    <c:set var="coupon" value="${requestScope.coupon}" />
                    <c:set var="couponEligible" value="true" />
                    <c:if test="${not empty coupon and not empty coupon.minOrderAmount and subtotal < coupon.minOrderAmount}">
                        <c:set var="couponEligible" value="false" />
                    </c:if>

                    <c:set var="discountAmount" value="0" />
                    <c:if test="${not empty coupon and couponEligible}">
                        <c:choose>
                            <c:when test="${coupon.discountType eq 'PERCENT'}">
                                <c:set var="calcDiscount" value="${subtotal * coupon.discountValue / 100}" />
                                <c:if test="${not empty coupon.maxDiscountAmount and calcDiscount > coupon.maxDiscountAmount}">
                                    <c:set var="calcDiscount" value="${coupon.maxDiscountAmount}" />
                                </c:if>
                                <c:set var="discountAmount" value="${calcDiscount}" />
                            </c:when>
                            <c:when test="${coupon.discountType eq 'FIXED'}">
                                <c:set var="discountAmount" value="${coupon.discountValue}" />
                            </c:when>
                        </c:choose>
                    </c:if>

                    <c:if test="${discountAmount > subtotal}">
                        <c:set var="discountAmount" value="${subtotal}" />
                    </c:if>

                    <%-- 3. Tổng thanh toán (Order.totalAmount / Payment.amount) --%>
                    <c:set var="totalAmount" value="${subtotal - discountAmount}" />
                    <c:if test="${totalAmount < 0}">
                        <c:set var="totalAmount" value="0" />
                    </c:if>

                    <form action="CheckoutServlet" method="post" class="checkout-layout">
                    	<c:if test="${not empty appliedCoupon}">
					        <input type="hidden" name="appliedCouponId" value="${appliedCoupon.couponId}">
					    </c:if>
                        <input type="hidden" name="action" value="confirm">
                        <input type="hidden" name="cartId" value="${requestScope.cart.cartId}">
                        <c:if test="${not empty coupon and couponEligible}">
                            <input type="hidden" name="couponId" value="${coupon.couponId}">
                        </c:if>

                        <!-- CỘT TRÁI -->
                        <section class="checkout-main">

                            <!-- 1. Thông tin người nhận -> lưu vào Order -->
                            <div class="checkout-card">
                                <div class="checkout-card-header">
                                    <span class="step-badge">1</span>
                                    <h2>Thông tin người nhận</h2>
                                </div>

                                <div class="checkout-form-grid">
                                    <div class="checkout-field">
                                        <label for="recipientName">Họ và tên người nhận <span class="required">*</span></label>
                                        <input type="text"
                                               id="recipientName"
                                               name="recipientName"
                                               class="checkout-input"
                                               maxlength="100"
                                               required
                                               autocomplete="name"
                                               placeholder="Nhập họ tên người nhận"
                                               value="${fn:escapeXml(param.recipientName)}">
                                    </div>

                                    <div class="checkout-field">
                                        <label for="recipientPhone">Số điện thoại <span class="required">*</span></label>
                                        <input type="tel"
                                               id="recipientPhone"
                                               name="recipientPhone"
                                               class="checkout-input"
                                               maxlength="20"
                                               pattern="[0-9+\-\s]{9,20}"
                                               title="Vui lòng nhập số điện thoại hợp lệ (9 đến 20 ký tự)"
                                               required
                                               autocomplete="tel"
                                               placeholder="VD: 0912345678"
                                               value="${fn:escapeXml(param.recipientPhone)}">
                                    </div>

                                    <div class="checkout-field checkout-field-full">
                                        <label for="recipientAddress">Địa chỉ giao hàng <span class="required">*</span></label>
                                        <textarea id="recipientAddress"
                                                  name="recipientAddress"
                                                  class="checkout-input checkout-textarea"
                                                  rows="3"
                                                  maxlength="255"
                                                  required
                                                  autocomplete="street-address"
                                                  placeholder="Số nhà, tên đường, phường/xã, quận/huyện, tỉnh/thành phố">${fn:escapeXml(param.recipientAddress)}</textarea>
                                    </div>
                                </div>
                            </div>

                            <!-- 2. Phương thức thanh toán -> lưu vào Payment.paymentMethod -->
                            <div class="checkout-card">
                                <div class="checkout-card-header">
                                    <span class="step-badge">2</span>
                                    <h2>Phương thức thanh toán</h2>
                                </div>

                                <c:set var="selectedMethod" value="${empty param.paymentMethod ? 'COD' : param.paymentMethod}" />

                                <div class="payment-grid">
                                    <label class="payment-card">
                                        <input type="radio" name="paymentMethod" value="COD" required
                                               ${selectedMethod eq 'COD' ? 'checked' : ''}>
                                        <div class="payment-card-body">
                                            <span class="payment-title">Thanh toán khi nhận hàng (COD)</span>
                                            <span class="payment-desc">Thanh toán tiền mặt trực tiếp khi nhận sách</span>
                                        </div>
                                    </label>

                                    <label class="payment-card">
                                        <input type="radio" name="paymentMethod" value="BANK_TRANSFER" required
                                               ${selectedMethod eq 'BANK_TRANSFER' ? 'checked' : ''}>
                                        <div class="payment-card-body">
                                            <span class="payment-title">Chuyển khoản ngân hàng</span>
                                            <span class="payment-desc">Chuyển khoản qua mã QR hoặc Internet Banking</span>
                                        </div>
                                    </label>
                                </div>
                            </div>

                            <!-- 3. Danh sách sản phẩm -->
                            <div class="checkout-card">
                                <div class="checkout-card-header">
                                    <span class="step-badge">3</span>
                                    <h2>Sản phẩm đặt mua</h2>
                                </div>

                                <div class="checkout-item-list">
                                    <c:forEach var="item" items="${requestScope.cart.cartItems}">
                                        <c:set var="lineTotal" value="${item.book.price * item.quantity}" />
                                        <c:set var="isOutOfStock" value="${item.book.stockQuantity <= 0}" />
                                        <c:set var="isOverStock" value="${item.book.stockQuantity > 0 and item.quantity > item.book.stockQuantity}" />

                                        <c:set var="rawImg" value="${fn:trim(item.book.coverImage)}" />
                                        <c:choose>
                                            <c:when test="${empty rawImg}">
                                                <c:set var="imgUrl" value="${ctx}/assets/images/default-book.png" />
                                            </c:when>
                                            <c:when test="${fn:startsWith(rawImg, 'http://') or fn:startsWith(rawImg, 'https://') or fn:startsWith(rawImg, '/')}">
                                                <c:set var="imgUrl" value="${rawImg}" />
                                            </c:when>
                                            <c:otherwise>
                                                <c:set var="imgUrl" value="${ctx}/${rawImg}" />
                                            </c:otherwise>
                                        </c:choose>

                                        <div class="checkout-item ${isOutOfStock or isOverStock ? 'has-error' : ''}"
                                             data-cart-item-id="${item.cartItemId}">
                                            <img src="${fn:escapeXml(imgUrl)}"
                                                 alt="${fn:escapeXml(item.book.title)}"
                                                 class="checkout-item-img">

                                            <div class="checkout-item-info">
                                                <a href="${ctx}/book?id=${item.book.bookId}" class="checkout-item-title">
                                                    <c:out value="${item.book.title}" />
                                                </a>

                                                <c:if test="${not empty item.book.isbn}">
                                                    <span class="checkout-item-meta">ISBN: <c:out value="${item.book.isbn}" /></span>
                                                </c:if>

                                                <span class="checkout-item-meta">
                                                    <fmt:formatNumber value="${item.book.price}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                                    × ${item.quantity}
                                                </span>

                                                <c:if test="${isOutOfStock}">
                                                    <span class="stock-badge">Sản phẩm đã hết hàng</span>
                                                </c:if>
                                                <c:if test="${isOverStock}">
                                                    <span class="stock-badge">Chỉ còn ${item.book.stockQuantity} cuốn trong kho</span>
                                                </c:if>
                                            </div>

                                            <div class="checkout-item-subtotal">
                                                <fmt:formatNumber value="${lineTotal}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </section>

                        <!-- CỘT PHẢI: TÓM TẮT ĐƠN HÀNG -->
                        <aside class="checkout-summary">
                            <h2>Tóm tắt đơn hàng</h2>

                            <div class="summary-list">
                                <div class="summary-row">
                                    <span>Tạm tính (${totalQuantity} sản phẩm)</span>
                                    <span class="summary-value">
                                        <fmt:formatNumber value="${subtotal}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                    </span>
                                </div>

                                <c:if test="${discountAmount > 0}">
                                    <div class="summary-row summary-discount">
                                        <span>Giảm giá</span>
                                        <span class="summary-value">
                                            -<fmt:formatNumber value="${discountAmount}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                        </span>
                                    </div>
                                </c:if>
                            </div>

                            <c:if test="${not empty coupon}">
                                <div class="coupon-pill ${couponEligible ? '' : 'is-ineligible'}">
                                    <span class="coupon-pill-label">
                                        ${couponEligible ? 'Mã ưu đãi đang áp dụng' : 'Mã ưu đãi chưa đủ điều kiện'}
                                    </span>

                                    <strong class="coupon-pill-value">
                                        <c:choose>
                                            <c:when test="${not empty coupon.description}">
                                                <c:out value="${coupon.description}" />
                                            </c:when>
                                            <c:otherwise>
                                                Mã giảm giá #${coupon.couponId}
                                            </c:otherwise>
                                        </c:choose>
                                    </strong>

                                    <span class="coupon-pill-meta">
                                        <c:choose>
                                            <c:when test="${coupon.discountType eq 'PERCENT'}">
                                                Giảm <fmt:formatNumber value="${coupon.discountValue}" type="number" maxFractionDigits="2" />%
                                                <c:if test="${not empty coupon.maxDiscountAmount}">
                                                    (tối đa <fmt:formatNumber value="${coupon.maxDiscountAmount}" type="number" groupingUsed="true" maxFractionDigits="0" />đ)
                                                </c:if>
                                            </c:when>
                                            <c:when test="${coupon.discountType eq 'FIXED'}">
                                                Giảm trực tiếp <fmt:formatNumber value="${coupon.discountValue}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                            </c:when>
                                        </c:choose>
                                    </span>

                                    <c:if test="${not empty coupon.expireDate}">
                                        <c:set var="expParts" value="${fn:split(coupon.expireDate, '-')}" />
                                        <span class="coupon-pill-meta">
                                            HSD: ${fn:length(expParts) == 3 ? expParts[2].concat('/').concat(expParts[1]).concat('/').concat(expParts[0]) : coupon.expireDate}
                                        </span>
                                    </c:if>

                                    <c:if test="${not couponEligible}">
                                        <span class="coupon-pill-warn">
                                            Cần đơn tối thiểu
                                            <fmt:formatNumber value="${coupon.minOrderAmount}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                        </span>
                                    </c:if>
                                </div>
                            </c:if>

                            <hr class="summary-divider">

                            <div class="summary-total">
                                <span>Tổng thanh toán</span>
                                <span class="summary-total-amount">
                                    <fmt:formatNumber value="${totalAmount}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                </span>
                            </div>

                            <button type="submit" class="checkout-submit-btn" ${hasStockError ? 'disabled' : ''}>
                                Xác nhận đặt hàng
                            </button>

                            <c:if test="${hasStockError}">
                                <p class="checkout-stock-note">
                                    Có sản phẩm hết hàng hoặc vượt quá tồn kho. Vui lòng
                                    <a href="${ctx}/cart">quay lại giỏ hàng</a> để điều chỉnh trước khi đặt hàng.
                                </p>
                            </c:if>
                        </aside>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/common/footer.jsp"/>

</body>
</html>