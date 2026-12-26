package com.bookhub.filter;

import com.bookhub.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {
        "/profile", "/profile/*",
        "/cart", "/cart/*",
        "/checkout", "/checkout/*",
        "/orders", "/orders/*",
        "/coupon", "/coupon/*",
        "/payment", "/payment/*",
        "/review", "/review/*"
})
public class AuthenticationFilter extends HttpFilter {

    public static final String SESSION_USER_KEY = "currentUser";
    public static final String SESSION_REDIRECT_KEY = "redirectAfterLogin";

    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        User currentUser = (session != null)
                ? (User) session.getAttribute(SESSION_USER_KEY)
                : null;

        if (currentUser == null) {
            HttpSession targetSession = request.getSession(true);
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String uri = request.getRequestURI();
                String query = request.getQueryString();
                String fullTarget = (query != null && !query.isEmpty())
                        ? uri + "?" + query
                        : uri;
                targetSession.setAttribute(SESSION_REDIRECT_KEY, fullTarget);
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        chain.doFilter(request, response);
    }
}
