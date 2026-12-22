package com.bookhub.controller.customer;

import com.bookhub.filter.AuthenticationFilter;
import com.bookhub.model.User;
import com.bookhub.service.CouponService;
import com.bookhub.service.CouponService.CouponApplicationResult;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(name = "CouponServlet", urlPatterns = {"/coupon"})
public class CouponServlet extends HttpServlet {

    public static final String SESSION_APPLIED_COUPON = "appliedCoupon";
    public static final String SESSION_COUPON_RESULT = "appliedCouponResult";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User currentUser = (session != null)
                ? (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY)
                : null;
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String returnUrl = resolveSafeReturnUrl(request, request.getParameter("returnUrl"));

        synchronized (session.getId().intern()) {
            if ("remove".equalsIgnoreCase(action)) {
                session.removeAttribute(SESSION_APPLIED_COUPON);
                session.removeAttribute(SESSION_COUPON_RESULT);
                session.setAttribute("couponSuccessMessage", "Đã gỡ mã giảm giá khỏi đơn hàng.");
                response.sendRedirect(returnUrl);
                return;
            }

            try {
                int couponId = parseCouponId(request.getParameter("couponId"));
                BigDecimal orderTotal = parseOrderTotal(request.getParameter("orderTotal"), session);

                CouponService couponService = new CouponService();
                CouponApplicationResult result = couponService.validateAndApplyCoupon(
                        couponId,
                        currentUser,
                        orderTotal
                );

                session.setAttribute(SESSION_APPLIED_COUPON, result.getCoupon());
                session.setAttribute(SESSION_COUPON_RESULT, result);
                session.setAttribute(
                        "couponSuccessMessage",
                        "Áp dụng mã #" + result.getCoupon().getCouponId()
                                + " thành công! Được giảm " + result.getDiscountAmount() + " ₫."
                );
            } catch (IllegalArgumentException e) {
                session.removeAttribute(SESSION_APPLIED_COUPON);
                session.removeAttribute(SESSION_COUPON_RESULT);
                session.setAttribute("couponErrorMessage", e.getMessage());
            }
        }

        response.sendRedirect(returnUrl);
    }

    private int parseCouponId(String rawCouponId) {
        if (rawCouponId == null || rawCouponId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập hoặc chọn mã định danh Coupon.");
        }
        String cleaned = rawCouponId.trim().toUpperCase();
        if (cleaned.startsWith("CP-")) {
            cleaned = cleaned.substring(3);
        } else if (cleaned.startsWith("#")) {
            cleaned = cleaned.substring(1);
        }
        try {
            int id = Integer.parseInt(cleaned);
            if (id <= 0) {
                throw new IllegalArgumentException("Mã Coupon không hợp lệ.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Mã định danh Coupon phải là số nguyên dương (ví dụ: 1 hoặc CP-1).");
        }
    }

    private BigDecimal parseOrderTotal(String rawOrderTotal, HttpSession session) {
        if (rawOrderTotal != null && !rawOrderTotal.trim().isEmpty()) {
            try {
                return new BigDecimal(rawOrderTotal.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Tổng tiền đơn hàng không hợp lệ.");
            }
        }
        Object sessionTotal = session.getAttribute("cartTotal");
        if (sessionTotal instanceof BigDecimal) {
            return (BigDecimal) sessionTotal;
        }
        throw new IllegalArgumentException("Vui lòng cung cấp tổng tiền đơn hàng để tính mức giảm giá.");
    }

    private String resolveSafeReturnUrl(HttpServletRequest request, String returnUrl) {
        String ctx = request.getContextPath();
        if (returnUrl != null && !returnUrl.isEmpty()
                && !returnUrl.contains("://") && !returnUrl.startsWith("//")) {
            if (returnUrl.startsWith(ctx + "/")) {
                return returnUrl;
            }
            if (returnUrl.startsWith("/")) {
                return ctx + returnUrl;
            }
        }
        return ctx + "/profile";
    }
}
