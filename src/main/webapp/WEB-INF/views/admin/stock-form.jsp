<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="url" value="${ctx}/admin/stock"/>
<c:set var="adminName"
       value="${empty sessionScope.currentUser.fullName
                ? 'Admin' : sessionScope.currentUser.fullName}"/>

<fmt:setLocale value="vi_VN" scope="page"/>

<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Cập nhật tồn kho — BookHub Admin</title>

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

                <a href="${ctx}/admin/books">
                    Quản lý sách
                </a>

                <span>/</span>

                <a href="${url}">
                    Quản lý tồn kho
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
                        Cập nhật tồn kho
                    </h1>

                    <p class="admin-page-subtitle">

                        BK-<fmt:formatNumber
                            value="${book.bookId}"
                            pattern="0000"/>

                        ·

                        <c:out value="${book.title}"/>

                    </p>

                </div>

                <a class="admin-btn-outline" href="${url}">
                    Về danh sách
                </a>

            </div>

            <c:if test="${not empty requestScope.error}">

                <div class="bh-alert bh-alert-error" role="alert">
                    <c:out value="${requestScope.error}"/>
                </div>

            </c:if>

            <section class="admin-card">

                <div class="admin-card-header">

                    <h2 class="admin-card-title">
                        Điều chỉnh số lượng
                    </h2>

                    <span class="admin-card-meta">
                        ISBN <c:out value="${book.isbn}" default="—"/>
                    </span>

                </div>

                <form class="admin-card-body admin-form-grid"
                      action="${url}"
                      method="post">

                    <input type="hidden"
                           name="action"
                           value="update">

                    <input type="hidden"
                           name="bookId"
                           value="${book.bookId}">

                    <div class="admin-field">

                        <label class="admin-label" for="current">
                            Tồn kho hiện tại (cuốn)
                        </label>

                        <input class="admin-input"
                               type="text"
                               id="current"
                               value="${book.stockQuantity}"
                               readonly>

                    </div>

                    <div class="admin-field">

                        <label class="admin-label" for="quantity">
                            Số lượng điều chỉnh (cuốn) *
                        </label>

                        <input class="admin-input"
                               type="number"
                               id="quantity"
                               name="quantity"
                               min="${0 - book.stockQuantity}"
                               max="${2147483647 - book.stockQuantity}"
                               step="1"
                               placeholder="Ví dụ 10 hoặc -3"
                               value="${empty requestScope.error
                                       ? '' : fn:escapeXml(param.quantity)}"
                               aria-describedby="hint"
                               required>

                        <span class="admin-cell-sub" id="hint">
                            Nhập 10 để thêm 10 cuốn hoặc -3 để giảm 3 cuốn.
                        </span>

                    </div>

                    <div class="admin-field admin-form-full">

                        <label class="admin-label" for="preview">
                            Tồn kho dự kiến sau khi lưu
                        </label>

                        <output id="preview"
                                for="current quantity"
                                aria-live="polite">
                            —
                        </output>

                    </div>

                    <div class="admin-form-full admin-actions-inline catalog-form-actions">

                        <a class="admin-btn-outline"
                           href="${url}">
                            Hủy
                        </a>

                        <button class="admin-btn-primary"
                                type="submit">
                            Lưu thay đổi
                        </button>

                    </div>

                </form>

            </section>

        </main>

    </div>

</div>

<script>
    const current = Number(document.getElementById('current').value);
    const quantity = document.getElementById('quantity');
    const preview = document.getElementById('preview');

    function updatePreview() {
        const delta = quantity.valueAsNumber;
        let message = '';

        if (quantity.validity.badInput ||
            (quantity.value && !/^-?[0-9]+$/.test(quantity.value))) {

            message = 'Vui lòng nhập số nguyên.';

        } else if (delta === 0) {

            message = 'Số lượng điều chỉnh phải khác 0.';

        } else if (current + delta < 0) {

            message = 'Số lượng giảm vượt quá tồn kho hiện tại.';

        } else if (current + delta > 2147483647) {

            message = 'Số lượng vượt quá giới hạn cho phép.';

        }

        quantity.setCustomValidity(message);

        preview.value = message ||
            (quantity.value ? (current + delta) + ' cuốn' : '—');
    }

    quantity.addEventListener('input', updatePreview);

    updatePreview();
</script>

</body>
</html>