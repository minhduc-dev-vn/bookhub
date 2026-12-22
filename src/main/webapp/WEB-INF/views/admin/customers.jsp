<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Quản lý khách hàng — BookHub Admin</title>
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
                <strong>Khách hàng</strong>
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
                    <h1 class="admin-page-title">Quản lý khách hàng</h1>
                    <p class="admin-page-subtitle">Tổng số tài khoản khách hàng: <strong><c:out value="${totalCustomers}" /></strong> (QD21).</p>
                </div>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="bh-alert bh-alert-error"><c:out value="${errorMessage}" /></div>
            </c:if>

            <section class="admin-card">
                <div class="admin-card-header">
                    <h2 class="admin-card-title">Danh sách khách hàng</h2>
                    <form class="admin-toolbar" action="${pageContext.request.contextPath}/admin/customers" method="get">
                        <input class="admin-search-input"
                               type="text"
                               name="keyword"
                               value="<c:out value='${keyword}' />"
                               placeholder="Tìm họ tên, username, email, SĐT..." />
                        <button class="admin-btn-outline admin-btn-sm" type="submit">Tìm kiếm</button>
                        <c:if test="${not empty keyword}">
                            <a class="admin-btn-outline admin-btn-sm" href="${pageContext.request.contextPath}/admin/customers">Xóa lọc</a>
                        </c:if>
                    </form>
                </div>

                <c:choose>
                    <c:when test="${empty customers}">
                        <p class="admin-empty">Chưa có tài khoản khách hàng nào phù hợp.</p>
                    </c:when>
                    <c:otherwise>
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>Mã KH</th>
                                <th>Họ và tên</th>
                                <th>Tên đăng nhập</th>
                                <th>Email</th>
                                <th>Số điện thoại</th>
                                <th>Vai trò</th>
                                <th>Thao tác</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="cust" items="${customers}">
                                <tr>
                                    <td><strong>KH-<c:out value="${cust.userId}" /></strong></td>
                                    <td><strong><c:out value="${cust.fullName}" /></strong></td>
                                    <td><c:out value="${cust.username}" /></td>
                                    <td><c:out value="${cust.email}" /></td>
                                    <td><c:out value="${not empty cust.phone ? cust.phone : '—'}" /></td>
                                    <td><span class="admin-badge admin-badge-green"><c:out value="${cust.role}" /></span></td>
                                    <td>
                                        <a class="admin-btn-outline admin-btn-sm"
                                           href="${pageContext.request.contextPath}/admin/customers?action=detail&amp;id=${cust.userId}">
                                            Xem chi tiết
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>
    </div>
</div>

</body>
</html>
