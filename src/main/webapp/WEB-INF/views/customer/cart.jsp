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
    <title>Giỏ hàng của bạn</title>
    <link rel="stylesheet" href="${ctx}/assets/css/common.css">
    <link rel="stylesheet" href="${ctx}/assets/css/customer.css">
    <link rel="stylesheet" href="${ctx}/assets/css/cart.css">
</head>
<body>

    <jsp:include page="/WEB-INF/views/common/header.jsp"/>

    <main class="cart-container">
        <div class="cart-header">
            <h1>Giỏ hàng của bạn</h1>
            <c:if test="${not empty requestScope.cart and not empty requestScope.cart.cartItems}">
                <span class="cart-count">(${fn:length(requestScope.cart.cartItems)} sản phẩm)</span>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${empty requestScope.cart or empty requestScope.cart.cartItems}">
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
                            <span>Sản phẩm</span>
                            <span>Đơn giá</span>
                            <span>Số lượng</span>
                            <span>Thành tiền</span>
                            <span></span>
                        </div>

                        <c:set var="subtotal" value="0" />
                        <c:forEach var="item" items="${requestScope.cart.cartItems}">
                            <c:set var="lineTotal" value="${item.book.price * item.quantity}" />
                            <c:set var="subtotal" value="${subtotal + lineTotal}" />

                            <div class="cart-item">
                                <div class="item-product">
                                    <c:set var="imgSrc" value="${fn:trim(item.book.coverImage)}"/>
                                    <img src="${empty item.book.coverImage ? ctx.concat('/assets/images/default-book.png') : imgSrc}"
                                         alt="${item.book.title}" class="item-img">
                                    <div class="item-info">
                                        <a href="${ctx}/book?id=${item.book.bookId}" class="item-name">
                                            ${item.book.title}
                                        </a>
                                        <c:if test="${not empty item.book.isbn}">
                                            <span class="item-variant">ISBN: ${item.book.isbn}</span>
                                        </c:if>
                                        <c:if test="${item.book.stockQuantity == 0}">
                                            <span class="item-variant">Hết hàng</span>
                                        </c:if>
                                    </div>
                                </div>

                                <div class="item-price">
                                    <fmt:formatNumber value="${item.book.price}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                </div>

                                <div class="item-quantity">
                                    <form action="CartServlet" method="post" class="qty-form">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="cartItemId" value="${item.cartItemId}">
                                        <button type="submit" name="quantity" value="${item.quantity - 1}" class="qty-btn">−</button>
                                        <input type="number" class="qty-input" value="${item.quantity}"
                                               min="1" max="${item.book.stockQuantity}" readonly>
                                        <button type="submit" name="quantity" value="${item.quantity + 1}" class="qty-btn"
                                                ${item.quantity >= item.book.stockQuantity ? 'disabled' : ''}>+</button>
                                    </form>
                                </div>

                                <div class="item-total">
                                    <fmt:formatNumber value="${lineTotal}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                                </div>

                                <div class="item-remove">
                                    <form action="CartServlet" method="post">
                                        <input type="hidden" name="action" value="remove">
                                        <input type="hidden" name="cartItemId" value="${item.cartItemId}">
                                        <button type="submit" class="btn-remove" title="Xóa sản phẩm">&times;</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>

                        <div class="cart-actions-bottom">
                            <a href="${ctx}/books" class="link-continue">← Tiếp tục mua sắm</a>
                        </div>
                    </section>

                    <aside class="cart-summary">
                        <h2>Tóm tắt đơn hàng</h2>

                        <form action="${ctx}/cart" method="post" class="voucher-form">
                            <input type="hidden" name="action" value="voucher">
                            <input type="text" name="code" placeholder="Nhập mã giảm giá..." class="voucher-input">
                            <button type="submit" class="btn-voucher">Áp dụng</button>
                        </form>

                        <div class="summary-row">
                            <span>Tạm tính</span>
                            <span><fmt:formatNumber value="${subtotal}" type="number" groupingUsed="true" maxFractionDigits="0" />đ</span>
                        </div>

                        <div class="summary-row">
                            <span>Phí vận chuyển</span>
                            <span>Miễn phí</span>
                        </div>

                        <c:if test="${not empty sessionScope.discount and sessionScope.discount > 0}">
                            <div class="summary-row discount">
                                <span>Giảm giá</span>
                                <span>-<fmt:formatNumber value="${sessionScope.discount}" type="number" groupingUsed="true" maxFractionDigits="0" />đ</span>
                            </div>
                        </c:if>

                        <hr class="summary-divider">

                        <c:set var="discountAmount" value="${empty sessionScope.discount ? 0 : sessionScope.discount}" />
                        <c:set var="grandTotal" value="${subtotal - discountAmount}" />
                        <c:if test="${grandTotal < 0}">
                            <c:set var="grandTotal" value="0" />
                        </c:if>

                        <div class="summary-row total">
                            <span>Tổng cộng</span>
                            <span class="total-amount">
                                <fmt:formatNumber value="${grandTotal}" type="number" groupingUsed="true" maxFractionDigits="0" />đ
                            </span>
                        </div>

                        <a href="${ctx}/checkout" class="btn-checkout">
                            Tiến hành thanh toán
                        </a>
                    </aside>
                </div>
            </c:otherwise>
        </c:choose>
    </main>

    <jsp:include page="/WEB-INF/views/common/footer.jsp"/>

</body>
</html>