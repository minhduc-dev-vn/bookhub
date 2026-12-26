<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<fmt:setLocale value="vi_VN" scope="page"/>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<c:set var="url" value="${ctx}/admin/specifications"/>

<c:set var="backUrl" value="${url}?bookId=${bookId}"/>

<c:set var="adminName"
       value="${empty sessionScope.currentUser.fullName
           ? 'Admin' : sessionScope.currentUser.fullName}"/>

<c:set var="editing" value="${formAction eq 'update'}"/>

<c:set var="heading"
       value="${editing
           ? 'Chỉnh sửa thông số'
           : 'Thêm thông số'}"/>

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

                <a href="${ctx}/admin/books">
                    Quản lý sách
                </a>

                <span>/</span>

                <a href="${backUrl}">
                    Thông số sách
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

                    <p class="admin-page-subtitle">

                        BK-<fmt:formatNumber
                            value="${bookId}"
                            pattern="0000"/>

                        ·

                        <c:out value="${book.title}"/>

                    </p>

                </div>

                <a class="admin-btn-outline"
                   href="${backUrl}">

                    Về danh sách

                </a>

            </div>

            <c:if test="${not empty requestScope.error}">

                <div class="bh-alert bh-alert-error" role="alert">

                    <c:out value="${requestScope.error}"/>

                </div>

            </c:if>

            <form method="post" action="${url}">

                <input type="hidden"
                       name="action"
                       value="${formAction}">

                <input type="hidden"
                       name="bookId"
                       value="${bookId}">

                <c:if test="${editing}">

                    <input type="hidden"
                           name="specificationId"
                           value="${specification.specificationId}">

                </c:if>

                <section class="admin-card">

                    <div class="admin-card-header">

                        <h2 class="admin-card-title">

                            Thông tin chi tiết

                        </h2>

                    </div>

                    <div class="admin-card-body">

                        <div class="admin-form-grid">

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="name">

                                    Tên thông số *

                                </label>

                                <input class="admin-input"
                                       type="text"
                                       id="name"
                                       name="name"
                                       value="${fn:escapeXml(specification.name)}"
                                       placeholder="Ví dụ: Số trang"
                                       maxlength="255"
                                       required>

                            </div>

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="value">

                                    Giá trị

                                </label>

                                <input class="admin-input"
                                       type="text"
                                       id="value"
                                       name="value"
                                       value="${fn:escapeXml(specification.value)}"
                                       placeholder="Ví dụ: 320 trang"
                                       maxlength="255">

                            </div>

                        </div>

                    </div>

                </section>

                <div class="admin-actions-inline catalog-form-actions">

                    <button type="submit"
                            class="admin-btn-primary">

                        ${editing ? 'Lưu thay đổi' : 'Thêm thông số'}

                    </button>

                    <a class="admin-btn-outline"
                       href="${backUrl}">

                        Hủy

                    </a>

                </div>

            </form>

        </main>

    </div>

</div>

</body>
</html>