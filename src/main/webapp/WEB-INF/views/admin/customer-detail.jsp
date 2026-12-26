<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Chi tiết khách hàng — BookHub Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css" type="text/css" />
</head>
<body>

<div class="admin-shell">
    <jsp:include page="/WEB-INF/views/common/admin-sidebar.jsp" />

    <div class="admin-main">
        <header class="admin-topbar">
            <div class="admin-breadcrumb">
                <span>Quản trị</span>
                <span>/</span>
                <a href="${pageContext.request.contextPath}/admin/customers">Khách hàng</a>
                <span>/</span>
                <strong>KH-<c:out value="${customer.userId}" /></strong>
            </div>
            <div class="admin-user-bar">
                <div class="admin-user-pill">
                    <span class="admin-avatar">
                        <c:out value="${not empty sessionScope.currentUser ? fn:substring(sessionScope.currentUser.fullName, 0, 1) : 'A'}" />
                    </span>
                    <span class="admin-user-name">
                        <c:out value="${not empty sessionScope.currentUser ? sessionScope.currentUser.fullName : 'Admin'}" />
                    </span>
                </div>
                <a class="admin-btn-outline admin-btn-sm" href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
            </div>
        </header>

        <main class="admin-content">
            <div class="admin-page-header">
                <div>
                    <h1 class="admin-page-title"><c:out value="${customer.fullName}" /></h1>
                    <p class="admin-page-subtitle">Mã khách hàng: KH-<c:out value="${customer.userId}" /></p>
                </div>
                <a class="admin-btn-outline" href="${pageContext.request.contextPath}/admin/customers">Về danh sách</a>
            </div>

            <section class="admin-card">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Hồ sơ tài khoản khách hàng</h2>
                    <span class="admin-badge admin-badge-green"><c:out value="${customer.role}" /></span>
                </div>
                <div class="admin-card-body">
                    <div class="admin-detail-list">
                        <div class="admin-detail-row">
                            <span class="admin-detail-key">Mã định danh (userId)</span>
                            <span class="admin-detail-val">KH-<c:out value="${customer.userId}" /></span>
                        </div>
                        <div class="admin-detail-row">
                            <span class="admin-detail-key">Họ và tên</span>
                            <span class="admin-detail-val"><c:out value="${customer.fullName}" /></span>
                        </div>
                        <div class="admin-detail-row">
                            <span class="admin-detail-key">Tên đăng nhập</span>
                            <span class="admin-detail-val"><c:out value="${customer.username}" /></span>
                        </div>
                        <div class="admin-detail-row">
                            <span class="admin-detail-key">Địa chỉ Email</span>
                            <span class="admin-detail-val"><c:out value="${customer.email}" /></span>
                        </div>
                        <div class="admin-detail-row">
                            <span class="admin-detail-key">Số điện thoại</span>
                            <span class="admin-detail-val"><c:out value="${not empty customer.phone ? customer.phone : 'Chưa cập nhật'}" /></span>
                        </div>
                    </div>
                </div>
            </section>
        </main>
    </div>
</div>

</body>
</html>
