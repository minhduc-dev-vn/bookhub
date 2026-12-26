<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">

<head>

    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Thể loại — BookHub Admin</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/common.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/catalog.css">

</head>

<body>

<div class="admin-shell">

    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp"/>

    <div class="admin-main">

        <header class="admin-topbar">

            <div class="admin-breadcrumb">

                <span>Quản trị</span>
                <span>/</span>
                <strong>Thể loại</strong>

            </div>

            <div class="admin-user-bar">

                <div class="admin-user-pill">

                    <span class="admin-avatar">

                        <c:out value="${not empty sessionScope.currentUser
                            ? fn:substring(sessionScope.currentUser.fullName, 0, 1)
                            : 'A'}"/>

                    </span>

                    <span class="admin-user-name">

                        <c:out value="${not empty sessionScope.currentUser
                            ? sessionScope.currentUser.fullName
                            : 'Admin'}"/>

                    </span>

                </div>

                <a class="admin-btn-outline admin-btn-sm"
                   href="${pageContext.request.contextPath}/logout">

                    Đăng xuất

                </a>

            </div>

        </header>

        <main class="admin-content catalog-content">

            <div class="admin-page-header">

                <h1 class="admin-page-title">
                    Thể loại
                </h1>

                <a class="admin-btn-primary"
                   href="${pageContext.request.contextPath}/admin/categories?action=new">

                    + Thêm thể loại

                </a>

            </div>

            <c:if test="${not empty requestScope.error}">

                <div class="bh-alert bh-alert-error"
                     role="alert">

                    <c:out value="${requestScope.error}"/>

                </div>

            </c:if>

            <c:if test="${not empty sessionScope.successMessage}">

                <div class="bh-alert bh-alert-success"
                     role="status">

                    <c:out value="${sessionScope.successMessage}"/>

                </div>

                <c:remove var="successMessage" scope="session"/>

            </c:if>

            <section class="admin-card">

                <div class="admin-card-header">

                    <h2 class="admin-card-title">
                        Danh sách thể loại
                    </h2>

                    <span class="admin-card-meta">

                        ${fn:length(categories)} mục

                    </span>

                </div>

                <div class="catalog-table-wrapper">

                    <table class="admin-table catalog-table">

                        <thead>

                        <tr>
                            <th>Mã</th>
                            <th>Tên thể loại</th>
                            <th>Sách đang dùng</th>
                            <th>Thao tác</th>
                        </tr>

                        </thead>

                        <tbody>

                        <c:choose>

                            <c:when test="${empty categories}">

                                <tr>

                                    <td colspan="4"
                                        class="admin-empty">

                                        Chưa có thể loại nào.

                                    </td>

                                </tr>

                            </c:when>

                            <c:otherwise>

                                <c:forEach var="category"
                                           items="${categories}">

                                    <c:set var="count"
                                           value="${bookCounts[category.categoryId]}"/>

                                    <tr>

                                        <td>

                                            <strong>
                                                TL-<fmt:formatNumber
                                                    value="${category.categoryId}"
                                                    pattern="00"/>
                                            </strong>

                                        </td>

                                        <td>

                                            <c:out value="${category.name}"/>

                                        </td>

                                        <td>

                                            <c:out value="${count}"
                                                   default="—"/>

                                        </td>

                                        <td>

                                            <div class="admin-actions-inline">

                                                <a class="admin-btn-outline admin-btn-sm"
                                                   href="${pageContext.request.contextPath}/admin/categories?action=edit&amp;categoryId=${category.categoryId}">

                                                    Chỉnh sửa

                                                </a>

                                                <button type="button"
                                                        class="admin-btn-soft-danger admin-btn-sm"
                                                        onclick="document.getElementById('delete-${category.categoryId}').showModal()">

                                                    Xóa

                                                </button>

                                            </div>

                                            <dialog id="delete-${category.categoryId}"
                                                    class="catalog-dialog">

                                                <c:choose>

                                                    <c:when test="${count gt 0}">

                                                        <h2 class="admin-card-title">

                                                            Không thể xóa thể loại

                                                        </h2>

                                                        <p class="catalog-dialog-message">

                                                            Thể loại
                                                            <strong>
                                                                <c:out value="${category.name}"/>
                                                            </strong>
                                                            đang được ${count} sách sử dụng.

                                                            Hãy cập nhật các sách liên quan
                                                            trước khi xóa.

                                                        </p>

                                                        <form method="dialog">

                                                            <button class="admin-btn-outline">

                                                                Về danh sách

                                                            </button>

                                                        </form>

                                                    </c:when>

                                                    <c:otherwise>

                                                        <h2 class="admin-card-title">

                                                            Xác nhận xóa

                                                        </h2>

                                                        <p class="catalog-dialog-message">

                                                            Bạn có chắc chắn muốn xóa thể loại

                                                            <strong>
                                                                <c:out value="${category.name}"/>
                                                            </strong>

                                                            khỏi danh mục không?

                                                        </p>

                                                        <form method="post"
                                                              action="${pageContext.request.contextPath}/admin/categories">

                                                            <input type="hidden"
                                                                   name="action"
                                                                   value="delete">

                                                            <input type="hidden"
                                                                   name="categoryId"
                                                                   value="${category.categoryId}">

                                                            <div class="admin-actions-inline">

                                                                <button type="button"
                                                                        class="admin-btn-outline"
                                                                        onclick="this.closest('dialog').close()">

                                                                    Quay lại

                                                                </button>

                                                                <button type="submit"
                                                                        class="admin-btn-soft-danger">

                                                                    Xác nhận xóa

                                                                </button>

                                                            </div>

                                                        </form>

                                                    </c:otherwise>

                                                </c:choose>

                                            </dialog>

                                        </td>

                                    </tr>

                                </c:forEach>

                            </c:otherwise>

                        </c:choose>

                        </tbody>

                    </table>

                </div>

            </section>

        </main>

    </div>

</div>

</body>
</html>