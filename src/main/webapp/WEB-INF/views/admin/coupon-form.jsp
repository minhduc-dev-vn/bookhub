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

    <title>

        ${formAction eq 'update'
            ? 'Chỉnh sửa thể loại'
            : 'Thêm thể loại'} — BookHub Admin

    </title>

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

                <a href="${pageContext.request.contextPath}/admin/categories">
                    Thể loại
                </a>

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

                <div>

                    <h1 class="admin-page-title">

                        <c:choose>

                            <c:when test="${formAction eq 'update'}">

                                Chỉnh sửa thể loại

                            </c:when>

                            <c:otherwise>

                                Thêm thể loại

                            </c:otherwise>

                        </c:choose>

                    </h1>

                    <c:if test="${formAction eq 'update'}">

                        <p class="admin-page-subtitle">

                            TL-<fmt:formatNumber
                                value="${category.categoryId}"
                                pattern="00"/>

                            ·

                            <c:out value="${category.name}"/>

                        </p>

                    </c:if>

                </div>

                <a class="admin-btn-outline"
                   href="${pageContext.request.contextPath}/admin/categories">

                    Về danh sách

                </a>

            </div>

            <c:if test="${not empty requestScope.error}">

                <div class="bh-alert bh-alert-error"
                     role="alert">

                    <c:out value="${requestScope.error}"/>

                </div>

            </c:if>

            <form method="post"
                  action="${pageContext.request.contextPath}/admin/categories">

                <input type="hidden"
                       name="action"
                       value="${formAction}">

                <c:if test="${formAction eq 'update'}">

                    <input type="hidden"
                           name="categoryId"
                           value="${category.categoryId}">

                </c:if>

                <section class="admin-card">

                    <div class="admin-card-header">

                        <h2 class="admin-card-title">

                            Thông tin thể loại

                        </h2>

                    </div>

                    <div class="admin-card-body">

                        <div class="admin-form-grid">

                            <div class="admin-field">

                                <label class="admin-label"
                                       for="name">

                                    Tên thể loại *

                                </label>

                                <input class="admin-input"
                                       type="text"
                                       id="name"
                                       name="name"
                                       value="<c:out value='${category.name}'/>"
                                       placeholder="Nhập tên thể loại"
                                       maxlength="255"
                                       required>

                            </div>

                            <details class="admin-form-full catalog-extra"
                                     ${not empty requestScope.error ? 'open' : ''}>

                                <summary>

                                    Thông tin bổ sung

                                </summary>

                                <div class="admin-field">

                                    <label class="admin-label"
                                           for="description">

                                        Mô tả

                                    </label>

                                    <textarea class="admin-textarea"
                                              id="description"
                                              name="description"
                                              rows="4"
                                              placeholder="Nhập mô tả thể loại"><c:out value="${category.description}"/></textarea>

                                </div>

                            </details>

                        </div>

                    </div>

                </section>

                <div class="admin-actions-inline catalog-form-actions">

                    <button type="submit"
                            class="admin-btn-primary">

                        Lưu

                    </button>

                    <a class="admin-btn-outline"
                       href="${pageContext.request.contextPath}/admin/categories">

                        Hủy

                    </a>

                </div>

            </form>

        </main>

    </div>

</div>

</body>
</html>