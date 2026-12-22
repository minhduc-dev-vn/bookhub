<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="sharedFooterLoaded" value="true" scope="request" />
<div class="bh-container bh-footer-benefits-wrap">
    <p class="bh-support-note">Cần hỗ trợ đặt hàng? Liên hệ bộ phận chăm sóc khách hàng.</p>
    <section class="bh-benefits-bar" aria-label="Cam kết dịch vụ">
        <div class="bh-benefit-item">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-benefit-book.svg" width="28" height="28" alt="" />
            <div>
                <p class="bh-benefit-title">Kho sách phong phú</p>
                <p class="bh-benefit-sub">Nhiều tựa sách hay được tuyển chọn</p>
            </div>
        </div>
        <div class="bh-benefit-item">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-benefit-truck.svg" width="28" height="28" alt="" />
            <div>
                <p class="bh-benefit-title">Giao hàng tận nơi</p>
                <p class="bh-benefit-sub">Lựa chọn hình thức giao phù hợp</p>
            </div>
        </div>
        <div class="bh-benefit-item">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-benefit-book.svg" width="28" height="28" alt="" />
            <div>
                <p class="bh-benefit-title">Quà tặng miễn phí</p>
                <p class="bh-benefit-sub">Bao sách và bookmark</p>
            </div>
        </div>
        <div class="bh-benefit-item">
            <img src="${pageContext.request.contextPath}/assets/icons/icon-benefit-shield.svg" width="28" height="28" alt="" />
            <div>
                <p class="bh-benefit-title">Đổi trả nhanh chóng</p>
                <p class="bh-benefit-sub">Hỗ trợ khi sản phẩm bị lỗi</p>
            </div>
        </div>
    </section>
</div>

<footer class="bh-store-footer">
    <div class="bh-container">
        <div class="bh-footer-grid">
            <div>
                <p class="bh-footer-brand">BookHub</p>
                <p class="bh-footer-text">Sách hay cho mọi hành trình</p>
                <p class="bh-footer-text">
                    Khám phá tri thức, nuôi dưỡng cảm hứng và tìm thấy cuốn sách dành riêng cho bạn.
                </p>
            </div>
            <div>
                <p class="bh-footer-heading">HỖ TRỢ KHÁCH HÀNG</p>
                <ul class="bh-footer-list">
                    <li>Hướng dẫn đặt hàng</li>
                    <li>Phương thức thanh toán</li>
                    <li>Phương thức vận chuyển</li>
                    <li>Chính sách đổi trả</li>
                </ul>
            </div>
            <div>
                <p class="bh-footer-heading">CHÍNH SÁCH</p>
                <ul class="bh-footer-list">
                    <li>Chính sách bảo mật</li>
                    <li>Điều khoản sử dụng</li>
                    <li>Quy định đổi trả</li>
                    <li>Câu hỏi thường gặp</li>
                </ul>
            </div>
            <div>
                <p class="bh-footer-heading">LIÊN HỆ</p>
                <ul class="bh-footer-list">
                    <li>Hotline hỗ trợ khách hàng</li>
                    <li>Email: support@bookhub.vn</li>
                    <li>Thời gian: 08:00 – 17:00</li>
                </ul>
            </div>
        </div>
        <p class="bh-footer-copy">&copy; 2026 BookHub. Giao diện minh họa cho dự án website bán sách.</p>
    </div>
</footer>
