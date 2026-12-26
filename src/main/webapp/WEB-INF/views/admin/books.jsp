<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="url" value="${ctx}/admin/books"/>

<c:set var="adminName"
       value="${empty sessionScope.currentUser.fullName
           ? 'Admin' : sessionScope.currentUser.fullName}"/>

<fmt:setLocale value="vi_VN" scope="page"/>

<c:set var="lowOnly" value="${param.filter eq 'low'}"/>
<c:set var="threshold" value="${5}"/>
<c:set var="total" value="${0}"/>

<c:forEach var="b" items="${books}">

    <c:if test="${not lowOnly or b.stockQuantity le threshold}">
        <c:set var="total" value="${total + 1}"/>
    </c:if>

</c:forEach>

<!DOCTYPE html>
<html lang="vi">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Quản lý sách — BookHub Admin</title>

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
                <strong>Quản lý sách</strong>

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

                <h1 class="admin-page-title">
                    Quản lý sách
                </h1>

                <a class="admin-btn-primary"
                   href="${url}?action=new">
                    + Thêm sách
                </a>

            </div>

            <c:if test="${not empty requestScope.error}">

                <div class="bh-alert bh-alert-error" role="alert">
                    <c:out value="${requestScope.error}"/>
                </div>

            </c:if>

            <c:if test="${not empty sessionScope.bookSuccess}">

                <div class="bh-alert bh-alert-success" role="status">
                    <c:out value="${sessionScope.bookSuccess}"/>
                </div>

                <c:remove var="bookSuccess" scope="session"/>

            </c:if>

            <nav class="admin-toolbar" aria-label="Lọc sách">

                <a class="${lowOnly
                    ? 'admin-btn-outline'
                    : 'admin-btn-primary'}"
                   href="${url}">

                    Tất cả sách

                </a>

                <a class="${lowOnly
                    ? 'admin-btn-primary'
                    : 'admin-btn-outline'}"
                   href="${url}?filter=low">

                    Sắp hết / Hết hàng

                </a>

                <a class="admin-btn-outline"
                   href="${ctx}/admin/stock">

                    Quản lý tồn kho

                </a>

            </nav>

            <section class="admin-card">

                <div class="admin-card-header">

                    <h2 class="admin-card-title">
                        Danh sách sách
                    </h2>

                    <span class="admin-card-meta">
                        ${total} đầu sách
                    </span>

                </div>

                <div class="catalog-table-wrapper">

                    <table class="admin-table book-table">

                        <thead>

                        <tr>
                            <th>Tên sách</th>
                            <th>Tác giả</th>
                            <th>Giá bán</th>
                            <th>Tồn kho</th>
                            <th>Trạng thái</th>
                            <th>Thao tác</th>
                        </tr>

                        </thead>

                        <tbody>

                        <c:forEach var="book" items="${books}">

                            <c:set var="qty"
                                   value="${book.stockQuantity}"/>

                            <c:if test="${not lowOnly or qty le threshold}">

                                <tr>

                                    <td>

                                        <strong>
                                            <c:out value="${book.title}"/>
                                        </strong>

                                        <span class="admin-cell-sub">
                                            BK-<fmt:formatNumber
                                                value="${book.bookId}"
                                                pattern="0000"/>
                                        </span>

                                    </td>

                                    <td>

                                        <c:forEach var="author"
                                                   items="${book.authors}"
                                                   varStatus="status">

                                            <c:out value="${author.name}"/>

                                            <c:if test="${not status.last}">
                                                ,
                                            </c:if>

                                        </c:forEach>

                                    </td>

                                    <td>

                                        <fmt:formatNumber
                                                value="${book.price}"
                                                type="number"
                                                maxFractionDigits="2"/> ₫

                                    </td>

                                    <td>

                                        ${qty} cuốn

                                    </td>

                                    <td>

                                        <c:choose>

                                            <c:when test="${qty eq 0}">

                                                <span class="admin-badge admin-badge-red">
                                                    Hết hàng
                                                </span>

                                            </c:when>

                                            <c:when test="${qty le threshold}">

                                                <span class="admin-badge admin-badge-amber">
                                                    Sắp hết
                                                </span>

                                            </c:when>

                                            <c:otherwise>

                                                <span class="admin-badge admin-badge-green">
                                                    Còn hàng
                                                </span>

                                            </c:otherwise>

                                        </c:choose>

                                    </td>

                                    <td>

                                        <form class="admin-actions-inline"
                                              method="post"
                                              action="${url}"
                                              data-title="${fn:escapeXml(book.title)}"
                                              onsubmit="return confirm('Xóa sách “' + this.dataset.title + '” không?')">

                                            <a class="admin-btn-outline admin-btn-sm"
                                               href="${url}?action=edit&amp;bookId=${book.bookId}">

                                                Chỉnh sửa

                                            </a>

                                            <input type="hidden"
                                                   name="action"
                                                   value="delete">

                                            <input type="hidden"
                                                   name="bookId"
                                                   value="${book.bookId}">

                                            <button type="submit"
                                                    class="admin-btn-soft-danger admin-btn-sm">

                                                Xóa

                                            </button>

                                        </form>

                                    </td>

                                </tr>

                            </c:if>

                        </c:forEach>

                        <c:if test="${total eq 0}">

                            <tr>

                                <td colspan="6" class="admin-empty">
                                    Không có sách phù hợp.
                                </td>

                            </tr>

                        </c:if>

                        </tbody>

                    </table>

                </div>

            </section>

        </main>

    </div>

</div>

</body>
</html>