<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Đăng nhập — BookHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer.css" type="text/css" />
</head>
<body>

<jsp:include page="/WEB-INF/views/common/header.jsp" />

<main class="bh-container">
    <nav class="bh-breadcrumb" aria-label="Breadcrumb">
        <a href="${pageContext.request.contextPath}/">Trang chủ</a>
        <span>&nbsp;&nbsp;/&nbsp;&nbsp;</span>
        <span>Đăng nhập</span>
    </nav>

    <section class="bh-auth-section">
        <div class="bh-auth-card">
            <div class="bh-auth-form-wrap">
                <h1 class="bh-auth-title">Đăng nhập</h1>
                <p class="bh-auth-subtitle">Đăng nhập để theo dõi đơn hàng và tích điểm.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="bh-alert bh-alert-error"><c:out value="${errorMessage}" /></div>
                </c:if>
                <c:if test="${not empty successMessage}">
                    <div class="bh-alert bh-alert-success"><c:out value="${successMessage}" /></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <div class="bh-field-list">
                        <div class="bh-field">
                            <label class="bh-label" for="identifier">Email hoặc tên đăng nhập</label>
                            <div class="bh-input-wrap">
                                <input class="bh-input"
                                       type="text"
                                       id="identifier"
                                       name="identifier"
                                       value="<c:out value='${identifier}' />"
                                       placeholder="Nhập email hoặc tên đăng nhập của bạn"
                                       maxlength="100"
                                       required />
                            </div>
                        </div>

                        <div class="bh-field">
                            <label class="bh-label" for="loginPassword">Mật khẩu</label>
                            <div class="bh-input-wrap">
                                <input class="bh-input"
                                       type="password"
                                       id="loginPassword"
                                       name="password"
                                       placeholder="Nhập mật khẩu"
                                       maxlength="100"
                                       required />
                                <button class="bh-eye-toggle"
                                        type="button"
                                        aria-label="Hiện hoặc ẩn mật khẩu"
                                        onclick="var el=document.getElementById('loginPassword');el.type=(el.type==='password'?'text':'password');">
                                    <img src="${pageContext.request.contextPath}/assets/icons/icon-eye.svg" width="18" height="18" alt="" />
                                </button>
                            </div>
                        </div>
                    </div>

                    <div class="bh-auth-meta-row">
                        <label class="bh-checkbox-label">
                            <input type="checkbox" name="remember" />
                            <span>Ghi nhớ tài khoản</span>
                        </label>
                        <a class="bh-link-red" href="${pageContext.request.contextPath}/register">Tạo tài khoản mới?</a>
                    </div>

                    <button class="bh-btn-primary-lg" type="submit">ĐĂNG NHẬP</button>

                    <div class="bh-auth-switch">
                        <span>Chưa có tài khoản?</span>
                        <a class="bh-link-red" href="${pageContext.request.contextPath}/register">Đăng ký</a>
                    </div>

                    <div class="bh-divider"></div>

                    <a class="bh-btn-outline-lg" href="${pageContext.request.contextPath}/">
                        TIẾP TỤC MUA KHÔNG CẦN TÀI KHOẢN
                    </a>
                </form>
            </div>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />

</body>
</html>
