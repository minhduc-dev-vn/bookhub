<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>500 — Lỗi hệ thống | BookHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer.css" type="text/css" />
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp" />

<main class="bh-container bh-error-wrap">
    <section class="bh-error-card">
        <span class="bh-error-code">Lỗi 500</span>
        <h1 class="bh-error-title">Đã xảy ra sự cố phía máy chủ</h1>
        <p class="bh-error-desc">Hệ thống đang xử lý yêu cầu chưa thành công. Vui lòng thử lại sau ít phút.</p>
        <a class="bh-btn-primary-lg" href="${pageContext.request.contextPath}/">Quay về trang chủ</a>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />
</body>
</html>
