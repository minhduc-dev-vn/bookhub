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

@WebFilter(filterName = "AdminFilter", urlPatterns = {"/admin/*"})
public class AdminFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request,
                            HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        User currentUser = (session != null)
                ? (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY)
                : null;

        if (currentUser == null) {
            HttpSession targetSession = request.getSession(true);
            if ("GET".equalsIgnoreCase(request.getMethod())) {

                String target = request.getRequestURI();
                String query = request.getQueryString();

                if (query != null && !query.isEmpty()) {
                    target += "?" + query;
                }

                targetSession.setAttribute(
                        AuthenticationFilter.SESSION_REDIRECT_KEY,
                        target
                );
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (currentUser.getRole() != UserRole.ADMIN) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", "Bạn không có quyền truy cập khu vực quản trị.");
            getServletContext()
                    .getRequestDispatcher("/WEB-INF/views/error/403.jsp")
                    .forward(request, response);
            return;
        }

        chain.doFilter(request, response);
    }
}
