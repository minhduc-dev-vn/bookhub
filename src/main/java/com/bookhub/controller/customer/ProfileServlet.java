package com.bookhub.controller.customer;

import com.bookhub.filter.AuthenticationFilter;
import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import com.bookhub.service.CouponService;
import com.bookhub.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "ProfileServlet", urlPatterns = {"/profile"})
public class ProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        User sessionUser = getLoggedInUser(request);
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        UserService userService = new UserService();
        User freshUser = userService.getUserById(sessionUser.getUserId());
        if (freshUser == null) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        HttpSession session = request.getSession();
        synchronized (session.getId().intern()) {
            session.setAttribute(AuthenticationFilter.SESSION_USER_KEY, freshUser);
            consumeFlashMessages(session, request);
        }

        request.setAttribute("profileUser", freshUser);

        if (freshUser.getRole() == UserRole.CUSTOMER) {
            request.setAttribute(
                    "availableCoupons",
                    new CouponService().getAvailableCoupons()
            );
        }
        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/customer/profile.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        User sessionUser = getLoggedInUser(request);
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        UserService userService = new UserService();
        CouponService couponService = new CouponService();

        try {
            if ("changePassword".equals(action)) {
                String currentPassword = request.getParameter("currentPassword");
                String newPassword = request.getParameter("newPassword");
                String confirmPassword = request.getParameter("confirmPassword");
                userService.changePassword(
                        sessionUser.getUserId(),
                        currentPassword,
                        newPassword,
                        confirmPassword
                );
                request.setAttribute("successMessage", "Đổi mật khẩu thành công.");
            } else {
                String fullName = request.getParameter("fullName");
                String email = request.getParameter("email");
                String phone = request.getParameter("phone");
                User updated = userService.updateCustomerProfile(
                        sessionUser.getUserId(),
                        fullName,
                        email,
                        phone
                );
                HttpSession session = request.getSession();
                synchronized (session.getId().intern()) {
                    session.setAttribute(AuthenticationFilter.SESSION_USER_KEY, updated);
                }
                sessionUser = updated;
                request.setAttribute("successMessage", "Cập nhật thông tin cá nhân thành công.");
            }
        } catch (RuntimeException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }

        User latestUser = userService.getUserById(
                sessionUser.getUserId()
        );

        User profileUser = latestUser != null
                ? latestUser
                : sessionUser;

        request.setAttribute("profileUser", profileUser);

        if (profileUser.getRole() == UserRole.CUSTOMER) {
            request.setAttribute(
                    "availableCoupons",
                    couponService.getAvailableCoupons()
            );
        }

        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/customer/profile.jsp")
                .forward(request, response);
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null)
                ? (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY)
                : null;
    }

    private void consumeFlashMessages(HttpSession session, HttpServletRequest request) {
        Object couponSuccess = session.getAttribute("couponSuccessMessage");
        if (couponSuccess != null) {
            request.setAttribute("couponSuccessMessage", couponSuccess);
            session.removeAttribute("couponSuccessMessage");
        }
        Object couponError = session.getAttribute("couponErrorMessage");
        if (couponError != null) {
            request.setAttribute("couponErrorMessage", couponError);
            session.removeAttribute("couponErrorMessage");
        }
    }
}
