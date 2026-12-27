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

            <div>
                <a class="bh-review-inline-link" href="#reviews">
                    <span class="bh-stars" aria-hidden="true">
                        <c:forEach begin="1" end="5" var="st">
                            <span class="${st <= reviewSummary.roundedAverageStars ? 'bh-star-filled' : 'bh-star-empty'}">&#9733;</span>
                        </c:forEach>
                    </span>
                    <c:choose>
                        <c:when test="${reviewSummary.totalCount gt 0}">
                            <span>
                                <strong><fmt:formatNumber value="${reviewSummary.averageScore}" minFractionDigits="1" maxFractionDigits="1"/>/5</strong>
                                (<c:out value="${reviewSummary.totalCount}"/> đánh giá)
                            </span>
                        </c:when>
                        <c:otherwise>
                            <span>Chưa có đánh giá &middot; Viết đánh giá</span>
                        </c:otherwise>
                    </c:choose>
                </a>
            </div>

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

    <section class="info" id="reviews">

        <h2>Đánh giá &amp; Nhận xét từ độc giả</h2>

        <c:if test="${not empty reviewSuccessMessage}">
            <div class="bh-alert bh-alert-success">
                <c:out value="${reviewSuccessMessage}"/>
            </div>
        </c:if>

        <c:if test="${not empty reviewErrorMessage}">
            <div class="bh-alert bh-alert-error">
                <c:out value="${reviewErrorMessage}"/>
            </div>
        </c:if>

        <div class="bh-review-overview">

            <div class="bh-review-score-card">
                <div class="bh-review-score-big">
                    <c:choose>
                        <c:when test="${reviewSummary.totalCount gt 0}">
                            <fmt:formatNumber value="${reviewSummary.averageScore}"
                                              minFractionDigits="1"
                                              maxFractionDigits="1"/>
                        </c:when>
                        <c:otherwise>0,0</c:otherwise>
                    </c:choose>
                    <span>/ 5</span>
                </div>

                <div class="bh-stars bh-review-score-stars" aria-hidden="true">
                    <c:forEach begin="1" end="5" var="st">
                        <span class="${st <= reviewSummary.roundedAverageStars ? 'bh-star-filled' : 'bh-star-empty'}">&#9733;</span>
                    </c:forEach>
                </div>

                <div class="bh-review-score-count">
                    <c:out value="${reviewSummary.totalCount}"/> nhận xét từ khách hàng
                </div>
            </div>

            <div>
                <c:choose>
                    <c:when test="${not empty sessionScope.currentUser and sessionScope.currentUser.role == 'CUSTOMER'}">
                        <c:set var="selectedStar" value="${5}"/>
                        <c:choose>
                            <c:when test="${not empty reviewDraftScore}">
                                <c:set var="selectedStar" value="${reviewDraftScore}"/>
                            </c:when>
                            <c:when test="${not empty reviewSummary.currentUserReview}">
                                <c:set var="selectedStar" value="${reviewSummary.currentUserReview.roundedStars}"/>
                            </c:when>
                        </c:choose>

                        <c:set var="draftText" value=""/>
                        <c:choose>
                            <c:when test="${not empty reviewDraftContent}">
                                <c:set var="draftText" value="${reviewDraftContent}"/>
                            </c:when>
                            <c:when test="${not empty reviewSummary.currentUserReview}">
                                <c:set var="draftText" value="${reviewSummary.currentUserReview.content}"/>
                            </c:when>
                        </c:choose>

                        <div class="bh-review-form-card">
                            <div class="bh-review-form-title">
                                <c:choose>
                                    <c:when test="${not empty reviewSummary.currentUserReview}">
                                        Cập nhật đánh giá của bạn
                                    </c:when>
                                    <c:otherwise>
                                        Gửi đánh giá của bạn cho cuốn sách này
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="bh-review-form-sub">
                                Chọn mức chấm điểm từ 1 đến 5 sao và chia sẻ cảm nhận thật của bạn về nội dung sách.
                            </div>

                            <form action="${ctx}/review" method="post">
                                <input type="hidden" name="action" value="submit"/>
                                <input type="hidden" name="bookId" value="${book.bookId}"/>

                                <div class="bh-star-picker-row">
                                    <span class="bh-label">Chấm điểm:</span>
                                    <div class="bh-star-picker" role="radiogroup" aria-label="Chọn số sao đánh giá">
                                        <input type="radio" id="star5" name="score" value="5" ${selectedStar == 5 ? 'checked' : ''}/>
                                        <label for="star5" title="5 sao - Xuất sắc">&#9733;</label>

                                        <input type="radio" id="star4" name="score" value="4" ${selectedStar == 4 ? 'checked' : ''}/>
                                        <label for="star4" title="4 sao - Rất hay">&#9733;</label>

                                        <input type="radio" id="star3" name="score" value="3" ${selectedStar == 3 ? 'checked' : ''}/>
                                        <label for="star3" title="3 sao - Bình thường">&#9733;</label>

                                        <input type="radio" id="star2" name="score" value="2" ${selectedStar == 2 ? 'checked' : ''}/>
                                        <label for="star2" title="2 sao - Chưa hay">&#9733;</label>

                                        <input type="radio" id="star1" name="score" value="1" ${selectedStar == 1 ? 'checked' : ''}/>
                                        <label for="star1" title="1 sao - Kém">&#9733;</label>
                                    </div>
                                </div>

                                <div class="bh-field">
                                    <label class="bh-label" for="reviewContent">Nội dung nhận xét</label>
                                    <textarea class="bh-textarea"
                                              id="reviewContent"
                                              name="content"
                                              maxlength="2000"
                                              placeholder="Chia sẻ cảm nhận của bạn về nội dung, hình thức hoặc giá trị của cuốn sách..."
                                              required><c:out value="${draftText}"/></textarea>
                                </div>

                                <div class="bh-review-form-actions">
                                    <span class="bh-hint-text">Tối thiểu 3 ký tự, tối đa 2.000 ký tự.</span>
                                    <button class="bh-btn-action" type="submit">
                                        <c:choose>
                                            <c:when test="${not empty reviewSummary.currentUserReview}">
                                                Cập nhật đánh giá
                                            </c:when>
                                            <c:otherwise>
                                                Gửi đánh giá
                                            </c:otherwise>
                                        </c:choose>
                                    </button>
                                </div>
                            </form>
                        </div>
                    </c:when>

                    <c:when test="${empty sessionScope.currentUser}">
                        <div class="bh-review-prompt-box">
                            <div class="bh-review-prompt-text">
                                <strong>Bạn đã đọc cuốn sách này?</strong><br/>
                                Vui lòng đăng nhập tài khoản khách hàng để chấm điểm, gửi nhận xét và thích các đánh giá hữu ích.
                            </div>
                            <a class="bh-btn-action" href="${ctx}/review?bookId=${book.bookId}">
                                Đăng nhập để đánh giá
                            </a>
                        </div>
                    </c:when>

                    <c:otherwise>
                        <div class="bh-review-prompt-box">
                            <div class="bh-review-prompt-text">
                                Tài khoản <strong>Quản trị viên</strong> chỉ xem danh sách đánh giá và lượt thích của khách hàng.
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

        </div>

        <c:choose>
            <c:when test="${empty reviewSummary.reviews}">
                <div class="bh-review-empty">
                    Chưa có đánh giá nào cho cuốn sách này. Hãy là độc giả đầu tiên chia sẻ cảm nhận!
                </div>
            </c:when>

            <c:otherwise>
                <div class="bh-review-list">
                    <c:forEach var="rv" items="${reviewSummary.reviews}">
                        <c:set var="likeKey" value="rv_${rv.reviewId}"/>
                        <c:set var="isLiked" value="${not empty sessionScope.likedReviewMap and sessionScope.likedReviewMap[likeKey]}"/>
                        <c:set var="authorName" value="${not empty rv.user.fullName ? rv.user.fullName : rv.user.username}"/>

                        <div class="bh-review-item">
                            <div class="bh-review-item-head">
                                <div class="bh-review-author">
                                    <span class="bh-review-avatar" aria-hidden="true">
                                        <c:out value="${fn:toUpperCase(fn:substring(authorName, 0, 1))}"/>
                                    </span>
                                    <div>
                                        <div class="bh-review-author-name">
                                            <c:out value="${authorName}"/>
                                            <c:if test="${not empty sessionScope.currentUser and sessionScope.currentUser.userId == rv.user.userId}">
                                                <span class="bh-review-self-badge">Đánh giá của bạn</span>
                                            </c:if>
                                        </div>
                                        <div class="bh-review-rating-line">
                                            <span class="bh-stars" aria-hidden="true">
                                                <c:forEach begin="1" end="5" var="st">
                                                    <span class="${st <= rv.roundedStars ? 'bh-star-filled' : 'bh-star-empty'}">&#9733;</span>
                                                </c:forEach>
                                            </span>
                                            <span>
                                                <fmt:formatNumber value="${rv.score}" minFractionDigits="1" maxFractionDigits="1"/> / 5
                                            </span>
                                        </div>
                                    </div>
                                </div>

                                <div>
                                    <c:choose>
                                        <c:when test="${not empty sessionScope.currentUser and sessionScope.currentUser.role == 'CUSTOMER'}">
                                            <form class="bh-review-like-form" action="${ctx}/review" method="post">
                                                <input type="hidden" name="action" value="like"/>
                                                <input type="hidden" name="bookId" value="${book.bookId}"/>
                                                <input type="hidden" name="reviewId" value="${rv.reviewId}"/>
                                                <button type="submit"
                                                        class="bh-review-like-btn ${isLiked ? 'is-liked' : ''}"
                                                        title="${isLiked ? 'Bỏ thích đánh giá này' : 'Thích đánh giá hữu ích này'}">
                                                    <span>&#9829;</span>
                                                    <span>${isLiked ? 'Đã thích' : 'Hữu ích'} (<c:out value="${rv.likeCount}"/>)</span>
                                                </button>
                                            </form>
                                        </c:when>

                                        <c:when test="${empty sessionScope.currentUser}">
                                            <a class="bh-review-like-btn"
                                               href="${ctx}/review?bookId=${book.bookId}"
                                               title="Đăng nhập để thích đánh giá này">
                                                <span>&#9829;</span>
                                                <span>Hữu ích (<c:out value="${rv.likeCount}"/>)</span>
                                            </a>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="bh-review-like-static">
                                                <span>&#9829;</span>
                                                <span><c:out value="${rv.likeCount}"/> lượt thích</span>
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <p class="bh-review-content"><c:out value="${rv.content}"/></p>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>

    </section>

</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

</body>
</html>