<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="url" value="${ctx}/books"/>

<fmt:setLocale value="vi_VN" scope="page"/>

<c:if test="${param.action eq 'category'}">

    <c:forEach var="cat" items="${categories}">

        <c:if test="${cat.categoryId eq param.categoryId}">
            <c:set var="selected" value="${cat}"/>
        </c:if>

    </c:forEach>

</c:if>

<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Danh mục sách | BookHub</title>

    <link rel="stylesheet" href="${ctx}/assets/css/common.css">
    <link rel="stylesheet" href="${ctx}/assets/css/customer.css">

    <style>
        .shop {
            padding-bottom: 44px;
            overflow-wrap: anywhere;
        }

        .shop h1 {
            font-size: 26px;
        }

        .topics,
        .filters,
        .filters form,
        .results {
            display: flex;
            gap: 8px;
            flex-wrap: wrap;
            align-items: center;
        }

        .topics {
            margin: 18px 0;
        }

        .topics a {
            padding: 7px 14px;
            border: 1px solid var(--bh-border);
            border-radius: 4px;
            font-size: 14px;
        }

        .topics a:hover,
        .topics .active {
            color: white;
            background: var(--bh-red);
            border-color: var(--bh-red);
        }

        .filters {
            padding: 16px 0;
            gap: 14px;
            border-block: 1px solid var(--bh-border);
        }

        .filters .bh-select,
        .filters .bh-input {
            width: 155px;
            height: 40px;
            padding: 0 9px;
        }

        .filters input[type=number] {
            width: 116px;
        }

        .results {
            justify-content: space-between;
            margin: 22px 0;
        }

        .shelf {
            display: grid;
            grid-template-columns: repeat(5, minmax(0, 1fr));
            gap: 28px 20px;
        }

        .item {
            display: flex;
            flex-direction: column;
            gap: 5px;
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

        .item h2 {
            font-size: 16px;
            margin-top: 7px;
        }

        .item small {
            color: var(--bh-text-muted);
        }

        .item:hover h2,
        .item strong,
        .item .sold {
            color: var(--bh-red);
        }

        .item strong {
            margin-top: auto;
            font-size: 18px;
        }

        @media (max-width: 1000px) {
            .shelf {
                grid-template-columns: repeat(3, minmax(0, 1fr));
            }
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

            .shelf {
                grid-template-columns: repeat(2, minmax(0, 1fr));
                gap: 22px 12px;
            }

            .filters form {
                width: 100%;
            }

            .filters .bh-select,
            .filters .bh-input {
                flex: 1;
                min-width: 90px;
            }
        }
    </style>

</head>

<body>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<main class="bh-container shop">

    <nav class="bh-breadcrumb" aria-label="Đường dẫn">

        <a href="${ctx}/">Trang chủ</a>

        ›

        <a href="${url}">Tất cả sách</a>

        <c:if test="${not empty selected}">

            ›

            <c:out value="${selected.name}"/>

        </c:if>

    </nav>

    <h1>

        <c:choose>

            <c:when test="${not empty selected}">

                <c:out value="${selected.name}"/>

            </c:when>

            <c:when test="${param.action eq 'search'
                            and not empty param.title}">

                Kết quả cho “<c:out value="${param.title}"/>”

            </c:when>

            <c:otherwise>

                Danh mục sách

            </c:otherwise>

        </c:choose>

    </h1>

    <c:if test="${not empty selected.description}">

        <p>
            <c:out value="${selected.description}"/>
        </p>

    </c:if>

    <nav class="topics" aria-label="Thể loại sách">

        <a class="${empty param.action or param.action eq 'list'
                    ? 'active' : ''}"
           href="${url}">
            Tất cả
        </a>

        <c:forEach var="cat" items="${categories}">

            <a class="${selected.categoryId eq cat.categoryId
                        ? 'active' : ''}"
               href="${url}?action=category&amp;categoryId=${cat.categoryId}">

                <c:out value="${cat.name}"/>

            </a>

        </c:forEach>

    </nav>

    <div class="filters">

        <form action="${url}" method="get">

            <input type="hidden" name="action" value="author">

            <select class="bh-select"
                    name="authorId"
                    aria-label="Tác giả"
                    required>

                <option value="">Tác giả</option>

                <c:forEach var="a" items="${authors}">

                    <option value="${a.authorId}"
                            ${param.action eq 'author'
                            and param.authorId eq a.authorId
                            ? 'selected' : ''}>

                        <c:out value="${a.name}"/>

                    </option>

                </c:forEach>

            </select>

            <button class="bh-btn-action-outline" type="submit">
                Lọc
            </button>

        </form>

        <form action="${url}" method="get">

            <input type="hidden" name="action" value="publisher">

            <select class="bh-select"
                    name="publisherId"
                    aria-label="Nhà xuất bản"
                    required>

                <option value="">Nhà xuất bản</option>

                <c:forEach var="p" items="${publishers}">

                    <option value="${p.publisherId}"
                            ${param.action eq 'publisher'
                            and param.publisherId eq p.publisherId
                            ? 'selected' : ''}>

                        <c:out value="${p.name}"/>

                    </option>

                </c:forEach>

            </select>

            <button class="bh-btn-action-outline" type="submit">
                Lọc
            </button>

        </form>

        <form action="${url}" method="get" id="priceForm">

            <input type="hidden" name="action" value="price">

            <input class="bh-input"
                   type="number"
                   name="min"
                   min="0"
                   step="0.01"
                   placeholder="Giá từ (₫)"
                   aria-label="Giá thấp nhất"
                   value="${fn:escapeXml(param.min)}"
                   required>

            <input class="bh-input"
                   type="number"
                   name="max"
                   min="0"
                   step="0.01"
                   placeholder="Đến (₫)"
                   aria-label="Giá cao nhất"
                   value="${fn:escapeXml(param.max)}"
                   required>

            <button class="bh-btn-action-outline" type="submit">
                Lọc giá
            </button>

        </form>

        <form action="${url}" method="get">

            <input type="hidden" name="action" value="isbn">

            <input class="bh-input"
                   type="text"
                   name="isbn"
                   placeholder="Nhập ISBN"
                   aria-label="ISBN"
                   maxlength="20"
                   pattern=".*\S.*"
                   value="${fn:escapeXml(param.isbn)}"
                   required>

            <button class="bh-btn-action" type="submit">
                Tìm
            </button>

        </form>

    </div>

    <div class="results">

        <strong>
            ${fn:length(books)} đầu sách
        </strong>

        <a class="bh-link-red" href="${url}">
            Xóa bộ lọc
        </a>

    </div>

    <c:if test="${empty books}">

        <p>
            Không tìm thấy sách phù hợp.
            Bạn hãy thử từ khóa hoặc thể loại khác.
        </p>

    </c:if>

    <div class="shelf">

        <c:forEach var="book" items="${books}">

            <a class="item"
               href="${url}?action=detail&amp;bookId=${book.bookId}">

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
                             alt=""
                             loading="lazy"
                             referrerpolicy="no-referrer"
                             onerror="this.remove()">

                    </c:if>

                    <span>Chưa có ảnh bìa</span>

                </div>

                <h2>
                    <c:out value="${book.title}"/>
                </h2>

                <small>

                    <c:forEach var="a"
                               items="${book.authors}"
                               varStatus="s">

                        <c:out value="${a.name}"/>${s.last ? '' : ', '}

                    </c:forEach>

                </small>

                <strong>

                    <fmt:formatNumber value="${book.price}"
                                      maxFractionDigits="2"/> ₫

                </strong>

                <c:if test="${book.stockQuantity le 0}">

                    <small class="sold">
                        Hết hàng
                    </small>

                </c:if>

            </a>

        </c:forEach>

    </div>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

<script>
    const form = document.getElementById('priceForm');

    const minPrice = form.elements.namedItem('min');
    const maxPrice = form.elements.namedItem('max');

    function checkPrice() {
        maxPrice.setCustomValidity(
            minPrice.valueAsNumber > maxPrice.valueAsNumber
                ? 'Giá tối đa phải lớn hơn hoặc bằng giá tối thiểu.'
                : ''
        );
    }

    form.addEventListener('input', checkPrice);

    checkPrice();
</script>

</body>
</html>