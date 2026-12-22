<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Đăng ký tài khoản — BookHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/common.css" type="text/css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/customer.css" type="text/css" />
</head>
<body>

<jsp:include page="/WEB-INF/views/common/header.jsp" />

<main class="bh-container">
    <nav class="bh-breadcrumb" aria-label="Breadcrumb">
        <a href="${pageContext.request.contextPath}/">Trang chủ</a>
        <span>&nbsp;&nbsp;/&nbsp;&nbsp;</span>
        <span>Đăng ký</span>
    </nav>

    <section class="bh-auth-section">
        <div class="bh-auth-card">
            <div class="bh-auth-form-wrap">
                <h1 class="bh-auth-title">Tạo tài khoản</h1>
                <p class="bh-auth-subtitle">Tạo tài khoản BookHub để bắt đầu tích điểm.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="bh-alert bh-alert-error"><c:out value="${errorMessage}" /></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/register" method="post">
                    <div class="bh-field-list">
                        <div class="bh-field">
                            <label class="bh-label" for="fullName">Họ và tên</label>
                            <input class="bh-input"
                                   type="text"
                                   id="fullName"
                                   name="fullName"
                                   value="<c:out value='${fullName}' />"
                                   placeholder="Nhập họ và tên"
                                   maxlength="100"
                                   required />
                        </div>

                        <div class="bh-form-row-2">
                            <div class="bh-field">
                                <label class="bh-label" for="username">Tên đăng nhập</label>
                                <input class="bh-input"
                                       type="text"
                                       id="username"
                                       name="username"
                                       value="<c:out value='${username}' />"
                                       placeholder="Ví dụ: minhanh99"
                                       maxlength="50"
                                       required />
                            </div>
                            <div class="bh-field">
                                <label class="bh-label" for="phone">Số điện thoại</label>
                                <input class="bh-input"
                                       type="text"
                                       id="phone"
                                       name="phone"
                                       value="<c:out value='${phone}' />"
                                       placeholder="09xxxxxxxx"
                                       maxlength="20" />
                            </div>
                        </div>

                        <div class="bh-field">
                            <label class="bh-label" for="email">Email</label>
                            <input class="bh-input"
                                   type="email"
                                   id="email"
                                   name="email"
                                   value="<c:out value='${email}' />"
                                   placeholder="Nhập email của bạn"
                                   maxlength="100"
                                   required />
                        </div>

                        <div class="bh-field">
                            <label class="bh-label" for="regPassword">Mật khẩu</label>
                            <div class="bh-input-wrap">
                                <input class="bh-input"
                                       type="password"
                                       id="regPassword"
                                       name="password"
                                       placeholder="Tối thiểu 8 ký tự"
                                       maxlength="100"
                                       required />
                                <button class="bh-eye-toggle"
                                        type="button"
                                        aria-label="Hiện hoặc ẩn mật khẩu"
                                        onclick="var el=document.getElementById('regPassword');el.type=(el.type==='password'?'text':'password');">
                                    <img src="${pageContext.request.contextPath}/assets/icons/icon-eye.svg" width="18" height="18" alt="" />
                                </button>
                            </div>
                        </div>

                        <div class="bh-field">
                            <label class="bh-label" for="confirmPassword">Xác nhận mật khẩu</label>
                            <div class="bh-input-wrap">
                                <input class="bh-input"
                                       type="password"
                                       id="confirmPassword"
                                       name="confirmPassword"
                                       placeholder="Nhập lại mật khẩu"
                                       maxlength="100"
                                       required />
                                <button class="bh-eye-toggle"
                                        type="button"
                                        aria-label="Hiện hoặc ẩn xác nhận mật khẩu"
                                        onclick="var el=document.getElementById('confirmPassword');el.type=(el.type==='password'?'text':'password');">
                                    <img src="${pageContext.request.contextPath}/assets/icons/icon-eye.svg" width="18" height="18" alt="" />
                                </button>
                            </div>
                        </div>
                    </div>

                    <p class="bh-terms-note">
                        Khi đăng ký, bạn đồng ý với Điều khoản sử dụng và Chính sách bảo mật của BookHub.
                    </p>

                    <button class="bh-btn-primary-lg" type="submit">ĐĂNG KÝ</button>

                    <div class="bh-auth-switch">
                        <span>Đã có tài khoản?</span>
                        <a class="bh-link-red" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                    </div>
                </form>
            </div>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/views/common/footer.jsp" />

</body>
</html>
