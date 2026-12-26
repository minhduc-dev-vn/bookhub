<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="url" value="${ctx}/books"/>
<c:set var="cartEnabled" value="${false}"/>

<fmt:setLocale value="vi_VN" scope="page"/>

<c:set var="catUrl"
       value="${url}?action=category&amp;categoryId=${book.category.categoryId}"/>

<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title><c:out value="${book.title}"/> | BookHub</title>

    <link rel="stylesheet" href="${ctx}/assets/css/common.css">
    <link rel="stylesheet" href="${ctx}/assets/css/customer.css">

    <style>
        .shop {
            padding-bottom: 44px;
            overflow-wrap: anywhere;
        }

        .cover {
            display: grid;
            place-items: center;
            background: #faf8f5;
            aspect-ratio: 4/5;
            padding: 10%;
        }

        .cover img {
            width: 100%;
            height: 100%;
            min-height: 0;
            object-fit: contain;
        }

        .cover img + span {
            display: none;
        }

        .cover span {
            color: var(--bh-text-muted);
            font-size: 14px;
        }

        .detail {
            display: grid;
            grid-template-columns: 34% minmax(0, 1fr);
            gap: 46px;
            align-items: start;
            margin: 22px 0 32px;
        }

        .detail h1 {
            font-size: 30px;
            line-height: 1.3;
        }

        .detail p {
            margin: 14px 0;
        }

        .detail .price {
            color: var(--bh-red);
            font-size: 28px;
            font-weight: 700;
        }

        .status {
            color: var(--bh-green-text);
            background: var(--bh-green-bg);
            padding: 5px 12px;
            border-radius: 20px;
            font-size: 14px;
        }

        .status.sold {
            color: var(--bh-red);
            background: var(--bh-pink-soft);
        }

        .info {
            margin-top: 28px;
            border-top: 1px solid var(--bh-border);
            padding-top: 20px;
        }

        .book-actions,
        .book-actions form {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 10px;
        }

        .book-actions {
            margin-top: 20px;
        }

        .book-actions input {
            width: 78px;
            height: 40px;
            padding: 0 8px;
            border: 1px solid var(--bh-border);
            border-radius: 7px;
            font: inherit;
        }

        .book-actions button:disabled {
            background: var(--bh-bg-table-head);
            color: var(--bh-text-muted);
            cursor: not-allowed;
        }

        .info h2 {
            font-size: 21px;
            margin-bottom: 14px;
        }

        .info p {
            white-space: pre-line;
            line-height: 1.8;
        }

        .info table {
            width: 100%;
            border-collapse: collapse;
            table-layout: fixed;
        }

        .info th,
        .info td {
            border: 1px solid var(--bh-border);
            padding: 12px 16px;
            text-align: left;
        }

        .info th {
            width: 32%;
            background: var(--bh-bg-table-head);
        }

        @media (max-width: 760px) {

            .bh-search-form {
                order: 3;
                flex: 1 0 100%;
                max-width: none;
            }

            .bh-search-input {
                min-width: 0;
            }

            .bh-header-actions,
            .bh-nav-inner,
            .bh-nav-links {
                gap: 12px;
                flex-wrap: wrap;
            }

            .bh-header-actions {
                max-width: 100%;
                overflow-wrap: anywhere;
            }

            .detail {
                grid-template-columns: 1fr;
                gap: 22px;
            }

            .cover {
                width: min(100%, 300px);
                margin: auto;
            }

            .detail h1 {
                font-size: 24px;
            }
        }
    </style>

</head>

<body>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="bh-container shop">

    <nav class="bh-breadcrumb" aria-label="Đường dẫn">

        <a href="${ctx}/">
            Trang chủ
        </a>

        ›

        <a href="${url}">
            Tất cả sách
        </a>

        ›

        <a href="${catUrl}">
            <c:out value="${book.category.name}"/>
        </a>

        ›

        <c:out value="${book.title}"/>

    </nav>

    <article class="detail">

        <div class="cover">

            <c:set var="img"
                   value="${fn:trim(book.coverImage)}"/>

            <c:if test="${not empty img
                        and not fn:startsWith(img, '//')}">

                <c:if test="${not fn:startsWith(img, 'https://')
                            and not fn:startsWith(img, 'http://')}">

                    <c:set var="img"
                           value="${ctx}${fn:startsWith(img, '/') ? '' : '/'}${img}"/>

                </c:if>

                <img src="${fn:escapeXml(img)}"
                     alt="${fn:escapeXml(book.title)}"
                     referrerpolicy="no-referrer"
                     onerror="this.remove()">

            </c:if>

            <span>Chưa có ảnh bìa</span>

        </div>

        <div>

            <h1>
                <c:out value="${book.title}"/>
            </h1>

            <p>

                Tác giả

                <c:forEach var="a"
                           items="${book.authors}"
                           varStatus="s">

                    <a class="bh-link-red"
                       href="${url}?action=author&amp;authorId=${a.authorId}"><c:out value="${a.name}"/></a>${s.last ? '' : ', '}

                </c:forEach>

            </p>

            <p>

                Nhà xuất bản

                <a class="bh-link-red"
                   href="${url}?action=publisher&amp;publisherId=${book.publisher.publisherId}">

                    <c:out value="${book.publisher.name}"/>

                </a>

            </p>

            <p class="price">

                <fmt:formatNumber value="${book.price}"
                                  maxFractionDigits="2"/> ₫

            </p>

            <p>

                <c:choose>

                    <c:when test="${book.stockQuantity gt 0}">

                        <span class="status">
                            Còn hàng
                        </span>

                    </c:when>

                    <c:otherwise>

                        <span class="status sold">
                            Hết hàng
                        </span>

                    </c:otherwise>

                </c:choose>

            </p>

            <div class="book-actions">

                <c:choose>

                    <c:when test="${sessionScope.currentUser.role == 'ADMIN'}">

                        <a class="bh-btn-action"
                           href="${ctx}/admin/books?action=edit&amp;bookId=${book.bookId}">
                            Chỉnh sửa sách
                        </a>

                        <a class="bh-btn-action-outline"
                           href="${ctx}/admin/stock?action=edit&amp;bookId=${book.bookId}">
                            Cập nhật tồn kho
                        </a>

                    </c:when>

                    <c:when test="${book.stockQuantity gt 0
                                    and empty sessionScope.currentUser}">

                        <a class="bh-btn-action" href="${ctx}/login">
                            Đăng nhập
                        </a>

                    </c:when>

                    <c:when test="${book.stockQuantity gt 0
                                    and sessionScope.currentUser.role == 'CUSTOMER'}">

                        <c:choose>

                            <c:when test="${cartEnabled}">

                                <form action="${ctx}/cart" method="post">

                                    <input type="hidden"
                                           name="action"
                                           value="add">

                                    <input type="hidden"
                                           name="bookId"
                                           value="${book.bookId}">

                                    <label for="quantity">
                                        Số lượng
                                    </label>

                                    <input type="number"
                                           id="quantity"
                                           name="quantity"
                                           min="1"
                                           max="${book.stockQuantity}"
                                           value="1"
                                           required>

                                    <button class="bh-btn-action"
                                            type="submit">
                                        Thêm vào giỏ hàng
                                    </button>

                                </form>

                            </c:when>

                            <c:otherwise>

                                <button class="bh-btn-action"
                                        type="button"
                                        disabled>
                                    Giỏ hàng chưa khả dụng
                                </button>

                            </c:otherwise>

                        </c:choose>

                    </c:when>

                </c:choose>

                <a class="bh-btn-action-outline" href="${catUrl}">
                    Xem sách cùng thể loại
                </a>

            </div>

        </div>

    </article>

    <section class="info">

        <h2>Thông tin chi tiết</h2>

        <table>

            <tbody>

            <tr>

                <th scope="row">ISBN</th>

                <td>
                    <c:out value="${book.isbn}"/>
                </td>

            </tr>

            <tr>

                <th scope="row">Thể loại</th>

                <td>

                    <a href="${catUrl}" class="bh-link-red">

                        <c:out value="${book.category.name}"/>

                    </a>

                </td>

            </tr>

            <c:forEach var="sp" items="${specifications}">

                <tr>

                    <th scope="row">
                        <c:out value="${sp.name}"/>
                    </th>

                    <td>
                        <c:out value="${sp.value}" default="—"/>
                    </td>

                </tr>

            </c:forEach>

            </tbody>

        </table>

    </section>

    <c:if test="${not empty book.description}">

        <section class="info">

            <h2>Giới thiệu sách</h2>

            <p><c:out value="${book.description}"/></p>

        </section>

    </c:if>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

</body>
</html>