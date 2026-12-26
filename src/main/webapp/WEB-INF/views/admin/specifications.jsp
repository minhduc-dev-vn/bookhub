<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<fmt:setLocale value="vi_VN" scope="page"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="url" value="${ctx}/admin/specifications"/>

<c:set var="adminName"
       value="${empty sessionScope.currentUser.fullName
           ? 'Admin' : sessionScope.currentUser.fullName}"/>

<!DOCTYPE html>
<html lang="vi">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Thông số sách — BookHub Admin</title>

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

                <a href="${ctx}/admin/books">
                    Quản lý sách
                </a>

                <span>/</span>

                <strong>Thông số sách</strong>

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
                        Thông số sách
                    </h1>

                    <p class="admin-page-subtitle">

                        BK-<fmt:formatNumber
                            value="${bookId}"
                            pattern="0000"/>

                        ·

                        <c:out value="${book.title}"/>

                    </p>

                </div>

                <div class="admin-actions-inline">

                    <a class="admin-btn-outline"
                       href="${ctx}/admin/books?action=edit&amp;bookId=${bookId}">

                        Về chỉnh sửa sách

                    </a>

                    <a class="admin-btn-primary"
                       href="${url}?action=new&amp;bookId=${bookId}">

                        + Thêm thông số

                    </a>

                </div>

            </div>

            <c:if test="${not empty requestScope.error}">

                <div class="bh-alert bh-alert-error" role="alert">

                    <c:out value="${requestScope.error}"/>

                </div>

            </c:if>

            <c:if test="${not empty sessionScope.specificationSuccess}">

                <div class="bh-alert bh-alert-success" role="status">

                    <c:out value="${sessionScope.specificationSuccess}"/>

                </div>

                <c:remove var="specificationSuccess" scope="session"/>

            </c:if>

            <section class="admin-card">

                <div class="admin-card-header">

                    <h2 class="admin-card-title">
                        Danh sách thông số
                    </h2>

                    <span class="admin-card-meta">
                        ${fn:length(specifications)} mục
                    </span>

                </div>

                <div class="catalog-table-wrapper">

                    <table class="admin-table catalog-table">

                        <thead>

                        <tr>
                            <th>STT</th>
                            <th>Tên thông số</th>
                            <th>Giá trị</th>
                            <th>Thao tác</th>
                        </tr>

                        </thead>

                        <tbody>

                        <c:forEach var="specification"
                                   items="${specifications}"
                                   varStatus="status">

                            <tr>

                                <td>

                                    ${status.count}

                                </td>

                                <td>

                                    <strong>

                                        <c:out value="${specification.name}"/>

                                    </strong>

                                </td>

                                <td>

                                    <c:out value="${empty specification.value
                                        ? '—' : specification.value}"/>

                                </td>

                                <td>

                                    <div class="admin-actions-inline">

                                        <a class="admin-btn-outline admin-btn-sm"
                                           href="${url}?action=edit&amp;bookId=${bookId}&amp;specificationId=${specification.specificationId}">

                                            Chỉnh sửa

                                        </a>

                                        <button type="button"
                                                class="admin-btn-soft-danger admin-btn-sm"
                                                onclick="document.getElementById('delete-${specification.specificationId}').showModal()">

                                            Xóa

                                        </button>

                                    </div>

                                    <dialog id="delete-${specification.specificationId}"
                                            class="catalog-dialog">

                                        <h2 class="admin-card-title">

                                            Xác nhận xóa

                                        </h2>

                                        <p class="catalog-dialog-message">

                                            Bạn có chắc chắn muốn xóa thông số

                                            <strong>
                                                <c:out value="${specification.name}"/>
                                            </strong>

                                            của sách

                                            <strong>
                                                <c:out value="${book.title}"/>
                                            </strong>

                                            không?

                                        </p>

                                        <form method="post"
                                              action="${url}">

                                            <input type="hidden"
                                                   name="action"
                                                   value="delete">

                                            <input type="hidden"
                                                   name="bookId"
                                                   value="${bookId}">

                                            <input type="hidden"
                                                   name="specificationId"
                                                   value="${specification.specificationId}">

                                            <div class="admin-actions-inline">

                                                <button type="button"
                                                        class="admin-btn-outline"
                                                        onclick="this.closest('dialog').close()">

                                                    Hủy

                                                </button>

                                                <button type="submit"
                                                        class="admin-btn-soft-danger">

                                                    Xác nhận xóa

                                                </button>

                                            </div>

                                        </form>

                                    </dialog>

                                </td>

                            </tr>

                        </c:forEach>

                        <c:if test="${empty specifications}">

                            <tr>

                                <td colspan="4"
                                    class="admin-empty">

                                    Sách này chưa có thông số.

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