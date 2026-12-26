package com.bookhub.controller.auth;

import com.bookhub.filter.AuthenticationFilter;
import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import com.bookhub.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final String REMEMBER_COOKIE_NAME = "bh_login_id";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User currentUser = (session != null)
                ? (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY)
                : null;
        if (currentUser != null) {
            redirectByRole(request, response, currentUser);
            return;
        }

        if ("1".equals(request.getParameter("registered"))) {
            request.setAttribute("successMessage", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        } else if ("1".equals(request.getParameter("logout"))) {
            request.setAttribute("successMessage", "Bạn đã đăng xuất khỏi hệ thống.");
        }

        String remembered = readCookieValue(request.getCookies(), REMEMBER_COOKIE_NAME);
        if (remembered != null && !remembered.isEmpty()) {
            request.setAttribute("identifier", remembered);
        }

        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String identifier = request.getParameter("identifier");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");

        UserService userService = new UserService();
        try {
            User authenticatedUser = userService.authenticate(identifier, password);

            HttpSession oldSession = request.getSession(false);
            String redirectTarget = null;
            if (oldSession != null) {
                Object saved = oldSession.getAttribute(AuthenticationFilter.SESSION_REDIRECT_KEY);
                if (saved instanceof String) {
                    redirectTarget = (String) saved;
                }
                oldSession.invalidate();
            }

            HttpSession newSession = request.getSession(true);
            synchronized (newSession.getId().intern()) {
                newSession.setAttribute(AuthenticationFilter.SESSION_USER_KEY, authenticatedUser);
            }

            if ("on".equalsIgnoreCase(remember) && identifier != null && !identifier.trim().isEmpty()) {
                String encoded = URLEncoder.encode(identifier.trim(), StandardCharsets.UTF_8);
                Cookie cookie = new Cookie(REMEMBER_COOKIE_NAME, encoded);
                cookie.setMaxAge(7 * 24 * 60 * 60);
                cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
                cookie.setHttpOnly(true);
                response.addCookie(cookie);
            }

            if (isSafeInternalRedirect(request, redirectTarget, authenticatedUser)) {
                response.sendRedirect(redirectTarget);
            } else {
                redirectByRole(request, response, authenticatedUser);
            }
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("identifier", identifier);
            getServletContext()
                    .getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                    .forward(request, response);
        }
    }

    private void redirectByRole(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        if (user.getRole() == UserRole.ADMIN) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/profile");
        }
    }

    private boolean isSafeInternalRedirect(HttpServletRequest request,
                                           String target,
                                           User user) {

        String ctx = request.getContextPath();

        if (target == null || !target.startsWith(ctx + "/")
                || target.contains("\r") || target.contains("\n")) {
            return false;
        }

        String path = target.substring(ctx.length()).split("\\?", 2)[0];

        if (!path.matches("/[a-zA-Z0-9_/-]+") || path.contains("//")) {
            return false;
        }

        String section = path.split("/", 3)[1];

        UserRole role = user.getRole();

        switch (section) {
            case "profile":
                return role == UserRole.ADMIN
                        || role == UserRole.CUSTOMER;

            case "admin":
                return role == UserRole.ADMIN;

            case "cart":
            case "checkout":
            case "orders":
            case "coupon":
            case "payment":
            case "review":
                return role == UserRole.CUSTOMER;

            default:
                return false;
        }
    }

    private String readCookieValue(Cookie[] cookies, String name) {
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (name.equals(c.getName())) {
                return java.net.URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
