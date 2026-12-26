<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<c:set var="sharedHeaderLoaded" value="true" scope="request" />

<header class="bh-store-header">

    <div class="bh-header-top">

        <div class="bh-container bh-header-top-inner">

            <a class="bh-brand-link"
               href="${pageContext.request.contextPath}/">

                <img class="bh-brand-icon"
                     src="${pageContext.request.contextPath}/assets/icons/icon-header-book.svg"
                     width="38"
                     height="38"
                     alt="BookHub" />

                <span>
                    <span class="bh-brand-title">Book Store</span>
                    <span class="bh-brand-subtitle">
                        NHÀ SÁCH TRỰC TUYẾN
                    </span>
                </span>

            </a>

            <form class="bh-search-form"
                  action="${pageContext.request.contextPath}/books"
                  method="get">

                <input type="hidden"
                       name="action"
                       value="search">

                <input class="bh-search-input"
                       type="text"
                       name="title"
                       value="<c:out value='${param.title}'/>"
                       placeholder="Bạn tìm sách gì?"
                       maxlength="120">

                <button class="bh-search-btn"
                        type="submit"
                        aria-label="Tìm kiếm">

                    <img src="${pageContext.request.contextPath}/assets/icons/icon-search.svg"
                         width="20"
                         height="20"
                         alt="">

                </button>

            </form>

            <div class="bh-header-actions">

                <c:choose>

                    <c:when test="${not empty sessionScope.currentUser}">

                        <a class="bh-header-action-link"
                           href="${pageContext.request.contextPath}/profile">

                            <img src="${pageContext.request.contextPath}/assets/icons/icon-user.svg"
                                 width="22"
                                 height="22"
                                 alt="" />

                            <span>
                                <c:out value="${sessionScope.currentUser.fullName}" />
                            </span>

                        </a>

                    </c:when>

                    <c:otherwise>

                        <a class="bh-header-action-link"
                           href="${pageContext.request.contextPath}/login">

                            <img src="${pageContext.request.contextPath}/assets/icons/icon-user.svg"
                                 width="22"
                                 height="22"
                                 alt="" />

                            <span>Tài khoản</span>

                        </a>

                    </c:otherwise>

                </c:choose>

                <c:if test="${not empty sessionScope.currentUser
                              && sessionScope.currentUser.role == 'CUSTOMER'}">

                    <a class="bh-header-action-link"
                       href="${pageContext.request.contextPath}/cart">

                        <img src="${pageContext.request.contextPath}/assets/icons/icon-cart.svg"
                             width="22"
                             height="22"
                             alt="" />

                        <span>Giỏ hàng</span>

                    </a>

                </c:if>

            </div>

        </div>

    </div>

    <nav class="bh-nav-row" aria-label="Điều hướng chính">

        <div class="bh-container bh-nav-inner">

            <a class="bh-all-cat-btn"
               href="${pageContext.request.contextPath}/books">

                &#9776;&nbsp;&nbsp;TẤT CẢ DANH MỤC

            </a>

            <ul class="bh-nav-links">

                <li>
                    <a href="${pageContext.request.contextPath}/books">
                        KHUYẾN MÃI
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/">
                        HỖ TRỢ KHÁCH HÀNG
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/books">
                        TIN SÁCH
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/books">
                        TỦ SÁCH
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/books">
                        KIẾN THỨC
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/">
                        VỀ BOOKHUB
                    </a>
                </li>

                <c:if test="${not empty sessionScope.currentUser
                              && sessionScope.currentUser.role == 'ADMIN'}">

                    <li>
                        <a href="${pageContext.request.contextPath}/admin/dashboard">
                            QUẢN TRỊ
                        </a>
                    </li>

                </c:if>

                <c:if test="${not empty sessionScope.currentUser}">

                    <li>
                        <a href="${pageContext.request.contextPath}/logout">
                            ĐĂNG XUẤT
                        </a>
                    </li>

                </c:if>

            </ul>

        </div>

    </nav>

</header>