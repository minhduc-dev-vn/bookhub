<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="url" value="${ctx}/admin/books"/>

<c:set var="adminName"
       value="${empty sessionScope.currentUser.fullName
           ? 'Admin' : sessionScope.currentUser.fullName}"/>

<c:set var="editing" value="${formAction eq 'update'}"/>
<c:set var="retry" value="${not empty requestScope.error}"/>

<c:set var="heading"
       value="${editing ? 'Chỉnh sửa sách' : 'Thêm sách'}"/>

<fmt:setLocale value="vi_VN" scope="page"/>

<!DOCTYPE html>
<html lang="vi">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>${heading} — BookHub Admin</title>

    <link rel="stylesheet" href="${ctx}/assets/css/common.css">
    <link rel="stylesheet" href="${ctx}/assets/css/admin.css">
    <link rel="stylesheet" href="${ctx}/assets/css/catalog.css">

</head>

<body>

<div class="admin-shell">

    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>

    <div class="admin-main">

        <header class="admin-topbar">

            <div class="admin-breadcrumb">

                <span>Quản trị</span>
                <span>/</span>

                <a href="${url}">
                    Quản lý sách
                </a>

            </div>

            <div class="admin-user-bar">

                <div class="admin-user-pill">

                    <span class="admin-avatar">
                        <c:out value="${fn:substring(adminName, 0, 1)}"/>
                    </span>

                    <span class="admin-user-name">
                        <c:out value="${adminName}"/>
                    </span>

                </div>

                <a class="admin-btn-outline admin-btn-sm"
                   href="${ctx}/logout">

                    Đăng xuất

                </a>

            </div>

        </header>

        <main class="admin-content catalog-content">

            <div class="admin-page-header">

                <div>

                    <h1 class="admin-page-title">
                        ${heading}
                    </h1>

                    <c:if test="${editing}">

                        <p class="admin-page-subtitle">

                            BK-<fmt:formatNumber
                                value="${book.bookId}"
                                pattern="0000"/>

                            ·

                            <c:out value="${book.title}"/>

                        </p>

                    </c:if>

                </div>

                <a class="admin-btn-outline" href="${url}">
                    Về danh sách
                </a>

            </div>

            <c:if test="${retry}">

                <div class="bh-alert bh-alert-error" role="alert">

                    <c:out value="${requestScope.error}"/>

                </div>

            </c:if>

            <form method="post" action="${url}">

                <input type="hidden"
                       name="action"
                       value="${formAction}">

                <c:if test="${editing}">

                    <input type="hidden"
                           name="bookId"
                           value="${book.bookId}">

                </c:if>

                <section class="admin-card">

                    <div class="admin-card-header">

                        <h2 class="admin-card-title">
                            Thông tin sách
                        </h2>

                    </div>

                    <div class="admin-card-body">

                        <div class="admin-form-grid">

                            <div class="admin-field">

                                <label class="admin-label" for="title">
                                    Tên sách *
                                </label>

                                <input class="admin-input"
                                       type="text"
                                       id="title"
                                       name="title"
                                       value="${fn:escapeXml(retry ? param.title : book.title)}"
                                       placeholder="Nhập tên sách"
                                       maxlength="255"
                                       required>

                            </div>

                            <div class="admin-field">

                                <span class="admin-label"
                                      id="authorsLabel">

                                    Tác giả *

                                </span>

                                <div class="book-author-list"
                                     role="group"
                                     aria-labelledby="authorsLabel">

                                    <c:forEach var="author"
                                               items="${authors}">

                                        <c:set var="chosen"
                                               value="${false}"/>

                                        <c:choose>

                                            <c:when test="${retry}">

                                                <c:forEach var="id"
                                                           items="${paramValues.authorIds}">

                                                    <c:if test="${id eq author.authorId.toString()}">

                                                        <c:set var="chosen"
                                                               value="${true}"/>

                                                    </c:if>

                                                </c:forEach>

                                            </c:when>

                                            <c:otherwise>

                                                <c:forEach var="bookAuthor"
                                                           items="${book.authors}">

                                                    <c:if test="${bookAuthor.authorId eq author.authorId}">

                                                        <c:set var="chosen"
                                                               value="${true}"/>

                                                    </c:if>

                                                </c:forEach>

                                            </c:otherwise>

                                        </c:choose>

                                        <label class="book-author-item">

                                            <input type="checkbox"
                                                   name="authorIds"
                                                   value="${author.authorId}"
                                                   ${chosen ? 'checked' : ''}>

                                            <span>
                                                <c:out value="${author.name}"/>
                                            </span>

                                        </label>

                                    </c:forEach>

                                    <c:if test="${empty authors}">

                                        <a class="book-form-link"
                                           href="${ctx}/admin/authors?action=new">

                                            Thêm tác giả trước khi lưu sách

                                        </a>

                                    </c:if>

                                </div>

                                <span class="admin-hint">
                                    Chọn ít nhất một tác giả.
                                </span>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="categoryId">

                                    Thể loại *

                                </label>

                                <select class="admin-select"
                                        id="categoryId"
                                        name="categoryId"
                                        required>

                                    <option value="">
                                        Chọn thể loại
                                    </option>

                                    <c:forEach var="category"
                                               items="${categories}">

                                        <c:set var="selectedCategory"
                                               value="${retry
                                                   ? param.categoryId eq category.categoryId.toString()
                                                   : book.category.categoryId eq category.categoryId}"/>

                                        <option value="${category.categoryId}"
                                                ${selectedCategory ? 'selected' : ''}>

                                            <c:out value="${category.name}"/>

                                        </option>

                                    </c:forEach>

                                </select>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="publisherId">

                                    Nhà xuất bản *

                                </label>

                                <select class="admin-select"
                                        id="publisherId"
                                        name="publisherId"
                                        required>

                                    <option value="">
                                        Chọn nhà xuất bản
                                    </option>

                                    <c:forEach var="publisher"
                                               items="${publishers}">

                                        <c:set var="selectedPublisher"
                                               value="${retry
                                                   ? param.publisherId eq publisher.publisherId.toString()
                                                   : book.publisher.publisherId eq publisher.publisherId}"/>

                                        <option value="${publisher.publisherId}"
                                                ${selectedPublisher ? 'selected' : ''}>

                                            <c:out value="${publisher.name}"/>

                                        </option>

                                    </c:forEach>

                                </select>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="price">

                                    Giá bán (₫) *

                                </label>

                                <input class="admin-input"
                                       type="number"
                                       id="price"
                                       name="price"
                                       value="${fn:escapeXml(retry ? param.price : book.price)}"
                                       min="0"
                                       max="9999999999.99"
                                       step="0.01"
                                       placeholder="Nhập giá bán"
                                       required>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="stockQuantity">

                                    Số lượng tồn kho *

                                </label>

                                <input class="admin-input"
                                       type="number"
                                       id="stockQuantity"
                                       name="stockQuantity"
                                       value="${fn:escapeXml(retry and not editing
                                           ? param.stockQuantity
                                           : book.stockQuantity)}"
                                       min="0"
                                       max="2147483647"
                                       step="1"
                                       placeholder="Nhập số lượng tồn kho"
                                       ${editing ? 'readonly' : 'required'}>

                                <c:if test="${editing}">

                                    <span class="admin-hint">
                                        Sử dụng chức năng điều chỉnh kho
                                        để thay đổi số lượng.
                                    </span>

                                </c:if>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="isbn">

                                    ISBN *

                                </label>

                                <input class="admin-input"
                                       type="text"
                                       id="isbn"
                                       name="isbn"
                                       value="${fn:escapeXml(retry ? param.isbn : book.isbn)}"
                                       placeholder="Nhập mã ISBN"
                                       maxlength="20"
                                       required>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="coverImage">

                                    Đường dẫn ảnh bìa

                                </label>

                                <input class="admin-input"
                                       type="text"
                                       id="coverImage"
                                       name="coverImage"
                                       value="${fn:escapeXml(retry ? param.coverImage : book.coverImage)}"
                                       placeholder="assets/images/books/ten-sach.jpg"
                                       maxlength="255">

                            </div>

                            <div class="admin-field admin-form-full">

                                <label class="admin-label"
                                       for="description">

                                    Mô tả sách

                                </label>

                                <textarea class="admin-textarea"
                                          id="description"
                                          name="description"
                                          rows="5"
                                          placeholder="Nhập nội dung mô tả sách"><c:out value="${retry ? param.description : book.description}"/></textarea>

                            </div>

                        </div>

                    </div>

                </section>

                <div class="admin-actions-inline catalog-form-actions">

                    <button type="submit"
                            class="admin-btn-primary">

                        ${editing ? 'Lưu thay đổi' : 'Thêm sách'}

                    </button>

                    <a class="admin-btn-outline"
                       href="${url}">

                        Hủy

                    </a>

                    <c:if test="${editing}">

                        <a class="admin-btn-outline"
                           href="${ctx}/admin/stock?action=edit&amp;bookId=${book.bookId}">

                            Điều chỉnh kho

                        </a>

                        <a class="admin-btn-outline"
                           href="${ctx}/admin/specifications?bookId=${book.bookId}">

                            Thông số sách

                        </a>

                    </c:if>

                </div>

            </form>

        </main>

    </div>

</div>

</body>
</html>