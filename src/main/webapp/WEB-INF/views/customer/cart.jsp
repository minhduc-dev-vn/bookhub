<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Giỏ hàng của bạn</title>
    <link rel="stylesheet" href="/bookhub/src/main/webapp/assets/css/cart.css">
</head>
<body>

    <jsp:include page="/WEB-INF/views/common/header.jsp"/>

    <main class="cart-container">
        <div class="cart-header">
            <h1>Giỏ hàng của bạn</h1>
            <c:if test="${not empty sessionScope.cart}">
                <span class="cart-count">(${sessionScope.cart.size()} sản phẩm)</span>
            </c:if>
        </div>

        <c:choose>
            <c:when test="${empty sessionScope.cart}">
                <div class="cart-empty">
                    <div class="empty-icon">🛒</div>
                    <h2>Giỏ hàng đang trống</h2>
                    <p>Hãy khám phá thêm các sản phẩm và thêm vào giỏ hàng nhé.</p>
                    <a href="${pageContext.request.contextPath}/home" class="btn-primary">Tiếp tục mua sắm</a>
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
                        <c:forEach var="item" items="${sessionScope.cart}">
                            <c:set var="lineTotal" value="${item.product.price * item.quantity}" />
                            <c:set var="subtotal" value="${subtotal + lineTotal}" />

                            <div class="cart-item">
                                <div class="item-product">
                                    <img src="${item.product.imageUrl}" alt="${item.product.name}" class="item-img">
                                    <div class="item-info">
                                        <a href="${pageContext.request.contextPath}/product?id=${item.product.id}" class="item-name">
                                            ${item.product.name}
                                        </a>
                                        <c:if test="${not empty item.variant}">
                                            <span class="item-variant">Phân loại: ${item.variant}</span>
                                        </c:if>
                                    </div>
                                </div>

                                <div class="item-price">
                                    <fmt:formatNumber value="${item.product.price}" type="number" groupingUsed="true" />đ
                                </div>

                                <div class="item-quantity">
                                    <form action="${pageContext.request.contextPath}/cart" method="post" class="qty-form">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <button type="submit" name="quantity" value="${item.quantity - 1}" class="qty-btn">−</button>
                                        <input type="number" class="qty-input" value="${item.quantity}" min="1" readonly>
                                        <button type="submit" name="quantity" value="${item.quantity + 1}" class="qty-btn">+</button>
                                    </form>
                                </div>

                                <div class="item-total">
                                    <fmt:formatNumber value="${lineTotal}" type="number" groupingUsed="true" />đ
                                </div>

                                <div class="item-remove">
                                    <form action="${pageContext.request.contextPath}/cart" method="post">
                                        <input type="hidden" name="action" value="remove">
                                        <input type="hidden" name="productId" value="${item.product.id}">
                                        <button type="submit" class="btn-remove" title="Xóa sản phẩm">&times;</button>
                                    </form>
                                </div>
                            </div>
                        </c:forEach>

                        <div class="cart-actions-bottom">
                            <a href="${pageContext.request.contextPath}/home" class="link-continue">← Tiếp tục mua sắm</a>
                            <form action="${pageContext.request.contextPath}/cart" method="post">
                                <input type="hidden" name="action" value="clear">
                                <button type="submit" class="btn-clear">Xóa toàn bộ giỏ hàng</button>
                            </form>
                        </div>
                    </section>

                    <aside class="cart-summary">
                        <h2>Tóm tắt đơn hàng</h2>

                        <form action="${pageContext.request.contextPath}/cart" method="post" class="voucher-form">
                            <input type="hidden" name="action" value="voucher">
                            <input type="text" name="code" placeholder="Nhập mã giảm giá..." class="voucher-input">
                            <button type="submit" class="btn-voucher">Áp dụng</button>
                        </form>

                        <div class="summary-row">
                            <span>Tạm tính</span>
                            <span><fmt:formatNumber value="${subtotal}" type="number" groupingUsed="true" />đ</span>
                        </div>

                        <div class="summary-row">
                            <span>Phí vận chuyển</span>
                            <span>Miễn phí</span>
                        </div>

                        <c:if test="${not empty sessionScope.discount and sessionScope.discount > 0}">
                            <div class="summary-row discount">
                                <span>Giảm giá</span>
                                <span>-<fmt:formatNumber value="${sessionScope.discount}" type="number" groupingUsed="true" />đ</span>
                            </div>
                        </c:if>

                        <hr class="summary-divider">

                        <c:set var="grandTotal" value="${subtotal - (empty sessionScope.discount ? 0 : sessionScope.discount)}" />
                        <div class="summary-row total">
                            <span>Tổng cộng</span>
                            <span class="total-amount">
                                <fmt:formatNumber value="${grandTotal}" type="number" groupingUsed="true" />đ
                            </span>
                        </div>

                        <a href="${pageContext.request.contextPath}/checkout" class="btn-checkout">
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