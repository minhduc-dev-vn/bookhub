<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="vi">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Giỏ hàng của bạn</title>
<link rel="stylesheet" href="${ctx}/assets/css/common.css">
<link rel="stylesheet" href="${ctx}/assets/css/customer.css">
<link rel="stylesheet" href="${ctx}/assets/css/cart.css">
</head>
<body>

	<jsp:include page="/WEB-INF/views/common/header.jsp" />

	<main class="cart-container">
		<div class="cart-header">
			<h1>Giỏ hàng của bạn</h1>
			<c:if
				test="${not empty requestScope.cart and not empty requestScope.cart.cartItems}">
				<span class="cart-count">(${fn:length(requestScope.cart.cartItems)}
					sản phẩm)</span>
			</c:if>
		</div>

		<c:choose>
			<c:when
				test="${empty requestScope.cart or empty requestScope.cart.cartItems}">
				<div class="cart-empty">
					<div class="empty-icon">🛒</div>
					<h2>Giỏ hàng đang trống</h2>
					<p>Hãy khám phá thêm các cuốn sách và thêm vào giỏ hàng nhé.</p>
					<a href="${ctx}/books" class="btn-primary">Tiếp tục mua sắm</a>
				</div>
			</c:when>

			<c:otherwise>
				<div class="cart-layout">
					<section class="cart-items">
						<div class="cart-table-head">
							<span>Sản phẩm</span> <span>Đơn giá</span> <span>Số lượng</span>
							<span>Thành tiền</span> <span></span>
						</div>

						<c:set var="subtotal" value="${requestScope.cart.getTotalPrice()}" />
						<c:set var="hasStockIssue" value="false" />

						<c:forEach var="item" items="${requestScope.cart.cartItems}">
							<c:set var="isInsufficient"
								value="${item.book.stockQuantity lt item.quantity or item.book.stockQuantity le 0}" />

							<c:if test="${isInsufficient}">
								<c:set var="hasStockIssue" value="true" />
							</c:if>

							<div
								class="cart-item ${isInsufficient ? 'cart-item-warning' : ''}">
								<div class="item-product">
									<c:set var="imgSrc" value="${fn:trim(item.book.coverImage)}" />
									<img
										src="${empty item.book.coverImage ? ctx.concat('/assets/images/default-book.png') : imgSrc}"
										alt="${item.book.title}" class="item-img">
									<div class="item-info">
										<a href="${ctx}/book?id=${item.book.bookId}" class="item-name">
											${item.book.title} </a>
										<c:if test="${not empty item.book.isbn}">
											<span class="item-variant">ISBN: ${item.book.isbn}</span>
										</c:if>

										<c:choose>
											<c:when test="${item.book.stockQuantity le 0}">
												<span class="stock-warning">⚠️ Sản phẩm đã hết hàng</span>
											</c:when>
											<c:when test="${item.book.stockQuantity lt item.quantity}">
												<span class="stock-warning"> ⚠️ Chỉ còn
													${item.book.stockQuantity} sản phẩm trong kho (bạn đang
													chọn ${item.quantity}) </span>
											</c:when>
										</c:choose>
									</div>
								</div>

								<div class="item-price">
									<fmt:formatNumber value="${item.book.price}" type="number"
										groupingUsed="true" maxFractionDigits="0" />
									đ
								</div>

								<div class="item-quantity">
									<form action="CartServlet" method="post" class="qty-form">
										<c:if test="${not empty appliedCoupon}">
									        <input type="hidden" name="appliedCouponId" value="${appliedCoupon.couponId}">
									    </c:if>
										<input type="hidden" name="action" value="update"> 
										<input type="hidden" name="cartItemId" value="${item.cartItemId}">
										<button type="submit" name="quantity"
											value="${item.quantity - 1}" class="qty-btn">−</button>
										<input type="number" class="qty-input"
											value="${item.quantity}" min="1"
											max="${item.book.stockQuantity}" readonly>
										<button type="submit" name="quantity"
											value="${item.quantity + 1}" class="qty-btn"
											${item.quantity >= item.book.stockQuantity ? 'disabled' : ''}>+</button>
									</form>
								</div>

								<div class="item-total">
									<fmt:formatNumber value="${item.getTotalPrice()}" type="number"
										groupingUsed="true" maxFractionDigits="0" />
									đ
								</div>

								<div class="item-remove">
									<form action="CartServlet" method="post">
										<c:if test="${not empty appliedCoupon}">
									        <input type="hidden" name="appliedCouponId" value="${appliedCoupon.couponId}">
									    </c:if>
										<input type="hidden" name="action" value="remove"> <input
											type="hidden" name="cartItemId" value="${item.cartItemId}">
										<button type="submit" class="btn-remove" title="Xóa sản phẩm">&times;</button>
									</form>
								</div>
							</div>
						</c:forEach>

						<div class="cart-actions-bottom">
							<a href="${ctx}/books" class="link-continue">← Tiếp tục mua
								sắm</a>
						</div>
					</section>

					<aside class="cart-summary">
						<h2>Tóm tắt đơn hàng</h2>

						<form action="CartServlet" method="get" class="voucher-form">
							<select
								name="appliedCouponId" class="voucher-input">
								<option value="">-- Chọn mã giảm giá --</option>

								<c:forEach var="coupon" items="${requestScope.coupons}">

									<option value="${coupon.couponId}"
										${coupon.couponId == sessionScope.selectedCouponId ? 'selected' : ''}
										${isDisabled ? 'disabled' : ''}>

										<c:choose>
											<c:when test="${coupon.discountType eq 'PERCENT'}">
                                                Giảm <fmt:formatNumber
													value="${coupon.discountValue}" maxFractionDigits="0" />%
                                                <c:if
													test="${not empty coupon.maxDiscountAmount and coupon.maxDiscountAmount gt 0}">
                                                    (tối đa <fmt:formatNumber
														value="${coupon.maxDiscountAmount}" type="number"
														groupingUsed="true" maxFractionDigits="0" />đ)
                                                </c:if>
											</c:when>
											<c:otherwise>
                                                Giảm <fmt:formatNumber
													value="${coupon.discountValue}" type="number"
													groupingUsed="true" maxFractionDigits="0" />đ
                                            </c:otherwise>
										</c:choose>

										<c:if test="${not empty coupon.description}">
                                            - ${fn:escapeXml(coupon.description)}
                                        </c:if> (Đơn tối thiểu
										<fmt:formatNumber value="${coupon.minOrderAmount}"
											type="number" groupingUsed="true" maxFractionDigits="0" />đ)

										<c:choose>
											<c:when test="${coupon.expired}"> [Hết hạn]</c:when>
											<c:when test="${coupon.usageLimitReached}"> [Hết lượt]</c:when>
											<c:when test="${isNotEnough}"> [Chưa đủ điều kiện]</c:when>
										</c:choose>
									</option>
								</c:forEach>
							</select>

							<button type="submit" class="btn-voucher">Áp dụng</button>
						</form>

						<div class="summary-row">
							<span>Tạm tính</span> <span><fmt:formatNumber
								value="${subtotal}" type="number" groupingUsed="true"
								maxFractionDigits="0" />đ</span>
						</div>

						<c:if
							test="${not empty appliedCoupon}">
							<c:set var="discountValue" value="${requestScope.appliedCoupon.calculateDiscount(subtotal)}" />
							<div class="summary-row discount">
								<span>Giảm giá</span> <span>-<fmt:formatNumber
										value="${discountValue}" type="number"
										groupingUsed="true" maxFractionDigits="0" />đ
								</span>
							</div>
						</c:if>
						
						<div class="summary-row total">
							<c:choose>
								<c:when test="${empty appliedCoupon}">
									<span>Tổng cộng</span> <span class="total-amount"> <fmt:formatNumber
											value="${subtotal}" type="number" groupingUsed="true"
											maxFractionDigits="0" />đ
									</span>
								</c:when>
								<c:otherwise>
									<span>Tổng cộng</span> <span class="total-amount"> <fmt:formatNumber
												value="${subtotal - discountValue}" type="number" groupingUsed="true"
												maxFractionDigits="0" />đ
									</span>
								</c:otherwise>
							</c:choose>
						</div>

						<c:if test="${hasStockIssue}">
							<div class="checkout-warning">Một số sản phẩm trong giỏ đã
								hết hàng hoặc vượt quá số lượng tồn kho. Vui lòng giảm số lượng
								hoặc xóa sản phẩm để tiếp tục thanh toán.</div>
						</c:if>

						<c:choose>
							<c:when test="${hasStockIssue}">
								<button type="button" class="btn-checkout" disabled>
									Tiến hành thanh toán</button>
							</c:when>
							<c:otherwise>
								<form action="CheckoutServlet" method="post">
									<input type="hidden" name="action" value="checkout">
									<c:if test="${not empty appliedCoupon}">
								        <input type="hidden" name="appliedCouponId" value="${appliedCoupon.couponId}">
								    </c:if>
									<button type="submit" class="btn-checkout">
										Tiến hành thanh toán</button>
								</form>
							</c:otherwise>
						</c:choose>
					</aside>
				</div>
			</c:otherwise>
		</c:choose>
	</main>

	<jsp:include page="/WEB-INF/views/common/footer.jsp" />

</body>
</html>