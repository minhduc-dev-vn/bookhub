package com.bookhub.filter;

import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(filterName = "CustomerFilter", urlPatterns = {
        "/cart/*",
        "/checkout/*",
        "/orders/*",
        "/coupon/*",
        "/payment/*",
        "/review/*"
})
public class CustomerFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain)
            throws IOException, ServletException {

        HttpSession session = request.getSession(false);
        User currentUser = null;

        if (session != null) {
            currentUser = (User) session.getAttribute(
                    AuthenticationFilter.SESSION_USER_KEY
            );
        }

        if (currentUser == null) {
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String target = request.getRequestURI();
                String query = request.getQueryString();

                if (query != null && !query.isEmpty()) {
                    target += "?" + query;
                }

                request.getSession(true).setAttribute(
                        AuthenticationFilter.SESSION_REDIRECT_KEY,
                        target
                );
            }

            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (currentUser.getRole() != UserRole.CUSTOMER) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }
}