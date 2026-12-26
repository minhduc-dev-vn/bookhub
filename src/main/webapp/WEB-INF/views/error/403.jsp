<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>403 — Từ chối truy cập | BookHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer.css" type="text/css" />
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<main class="bh-container bh-error-wrap">
    <section class="bh-error-card">
        <span class="bh-error-code">Lỗi 403</span>
        <h1 class="bh-error-title">Từ chối quyền truy cập</h1>
        <p class="bh-error-desc">
            <c:choose>
                <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}" /></c:when>
                <c:otherwise>Tài khoản của bạn không đủ quyền để truy cập trang này.</c:otherwise>
            </c:choose>
        </p>
        <a class="bh-btn-primary-lg" href="${pageContext.request.contextPath}/">Quay về trang chủ</a>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
</body>
</html>
