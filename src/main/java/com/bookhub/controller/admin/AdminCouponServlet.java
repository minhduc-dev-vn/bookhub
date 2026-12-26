package com.bookhub.controller.admin;

import com.bookhub.model.Coupon;
import com.bookhub.service.CouponService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet(name = "AdminCouponServlet", urlPatterns = {"/admin/coupons"})
public class AdminCouponServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        CouponService couponService = new CouponService();

        if ("new".equalsIgnoreCase(action)) {
            request.setAttribute("formMode", "create");
            request.setAttribute("todayIso", LocalDate.now().toString());
            getServletContext()
                    .getRequestDispatcher("/WEB-INF/views/admin/coupon-form.jsp")
                    .forward(request, response);
            return;
        }

        if ("edit".equalsIgnoreCase(action)) {
            int id = parsePositiveInt(request.getParameter("id"));
            Coupon coupon = (id > 0) ? couponService.getCouponById(id) : null;
            if (coupon == null) {
                response.sendRedirect(request.getContextPath() + "/admin/coupons?msg=notfound");
                return;
            }
            request.setAttribute("formMode", "edit");
            request.setAttribute("coupon", coupon);
            getServletContext()
                    .getRequestDispatcher("/WEB-INF/views/admin/coupon-form.jsp")
                    .forward(request, response);
            return;
        }

        if ("confirmDelete".equalsIgnoreCase(action)) {
            int id = parsePositiveInt(request.getParameter("id"));
            Coupon target = (id > 0) ? couponService.getCouponById(id) : null;
            if (target != null) {
                request.setAttribute("confirmDeleteCoupon", target);
            }
        }

        applyStatusBanner(request);
        String keyword = request.getParameter("keyword");
        List<Coupon> coupons = couponService.getCoupons(keyword);
        request.setAttribute("coupons", coupons);
        request.setAttribute("keyword", keyword);
        request.setAttribute("todayDate", LocalDate.now());
        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/admin/coupons.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        CouponService couponService = new CouponService();

        if ("delete".equalsIgnoreCase(action)) {
            int id = parsePositiveInt(request.getParameter("couponId"));
            try {
                couponService.deleteCoupon(id);
                response.sendRedirect(request.getContextPath() + "/admin/coupons?msg=deleted");
            } catch (RuntimeException e) {
                request.setAttribute("errorMessage", e.getMessage());
                request.setAttribute("coupons", couponService.getCoupons(null));
                request.setAttribute("todayDate", LocalDate.now());
                getServletContext()
                        .getRequestDispatcher("/WEB-INF/views/admin/coupons.jsp")
                        .forward(request, response);
            }
            return;
        }

        boolean isUpdate = "update".equalsIgnoreCase(action);
        int couponId = parsePositiveInt(request.getParameter("couponId"));
        String description = request.getParameter("description");
        String discountType = request.getParameter("discountType");
        String rawDiscountValue = request.getParameter("discountValue");
        String rawMinOrder = request.getParameter("minOrderAmount");
        String rawMaxDiscount = request.getParameter("maxDiscountAmount");
        String rawUsageLimit = request.getParameter("usageLimit");
        String rawPerUserLimit = request.getParameter("perUserLimit");
        String rawExpireDate = request.getParameter("expireDate");

        try {
            BigDecimal discountValue = parseRequiredDecimal(rawDiscountValue, "Giá trị giảm giá không hợp lệ.");
            BigDecimal minOrder = parseOptionalDecimal(rawMinOrder, BigDecimal.ZERO, "Giá trị đơn tối thiểu không hợp lệ.");
            BigDecimal maxDiscount = parseOptionalDecimal(rawMaxDiscount, null, "Mức giảm tối đa không hợp lệ.");
            int usageLimit = parseNonNegativeInt(rawUsageLimit, 0, "Giới hạn sử dụng tổng phải là số nguyên không âm.");
            int perUserLimit = parseNonNegativeInt(rawPerUserLimit, 0, "Giới hạn mỗi khách hàng phải là số nguyên không âm.");
            LocalDate expireDate = parseRequiredDate(rawExpireDate);

            if (isUpdate) {
                couponService.updateCoupon(
                        couponId,
                        description,
                        discountType,
                        discountValue,
                        minOrder,
                        maxDiscount,
                        usageLimit,
                        perUserLimit,
                        expireDate
                );
                response.sendRedirect(request.getContextPath() + "/admin/coupons?msg=updated");
            } else {
                couponService.createCoupon(
                        description,
                        discountType,
                        discountValue,
                        minOrder,
                        maxDiscount,
                        usageLimit,
                        perUserLimit,
                        expireDate
                );
                response.sendRedirect(request.getContextPath() + "/admin/coupons?msg=created");
            }
        } catch (RuntimeException e) {
            Coupon draft = new Coupon();
            if (isUpdate && couponId > 0) {
                Coupon old = couponService.getCouponById(couponId);
                if (old != null) {
                    draft.setUsedCount(old.getUsedCount());
                }
                draft.setCouponId(couponId);
            }
            draft.setDescription(description);
            draft.setDiscountType(discountType);
            request.setAttribute("formMode", isUpdate ? "edit" : "create");
            request.setAttribute("coupon", draft);
            request.setAttribute("rawDiscountValue", rawDiscountValue);
            request.setAttribute("rawMinOrderAmount", rawMinOrder);
            request.setAttribute("rawMaxDiscountAmount", rawMaxDiscount);
            request.setAttribute("rawUsageLimit", rawUsageLimit);
            request.setAttribute("rawPerUserLimit", rawPerUserLimit);
            request.setAttribute("rawExpireDate", rawExpireDate);
            request.setAttribute("errorMessage", e.getMessage());
            getServletContext()
                    .getRequestDispatcher("/WEB-INF/views/admin/coupon-form.jsp")
                    .forward(request, response);
        }
    }

    private void applyStatusBanner(HttpServletRequest request) {
        String msg = request.getParameter("msg");
        if ("created".equals(msg)) {
            request.setAttribute("successMessage", "Đã thêm mã giảm giá mới thành công.");
        } else if ("updated".equals(msg)) {
            request.setAttribute("successMessage", "Đã lưu thay đổi thông tin mã giảm giá.");
        } else if ("deleted".equals(msg)) {
            request.setAttribute("successMessage", "Đã xóa mã giảm giá khỏi danh sách.");
        } else if ("notfound".equals(msg)) {
            request.setAttribute("errorMessage", "Không tìm thấy mã giảm giá yêu cầu.");
        }
    }

    private int parsePositiveInt(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private int parseNonNegativeInt(String raw, int defaultVal, String errMsg) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < 0) {
                throw new IllegalArgumentException(errMsg);
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private BigDecimal parseRequiredDecimal(String raw, String errMsg) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException(errMsg);
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private BigDecimal parseOptionalDecimal(String raw, BigDecimal defaultVal, String errMsg) {
        if (raw == null || raw.trim().isEmpty()) {
            return defaultVal;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errMsg);
        }
    }

    private LocalDate parseRequiredDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ngày hết hạn.");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Định dạng ngày hết hạn không hợp lệ.");
        }
    }
}
