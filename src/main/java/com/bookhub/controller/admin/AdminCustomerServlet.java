package com.bookhub.controller.admin;

import com.bookhub.model.User;
import com.bookhub.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminCustomerServlet", urlPatterns = {"/admin/customers"})
public class AdminCustomerServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        UserService userService = new UserService();

        if ("detail".equalsIgnoreCase(action)) {
            int userId = parsePositiveInt(request.getParameter("id"));
            if (userId <= 0) {
                response.sendRedirect(request.getContextPath() + "/admin/customers");
                return;
            }
            User customer = userService.getCustomerById(userId);
            if (customer == null) {
                request.setAttribute("errorMessage", "Không tìm thấy thông tin khách hàng #" + userId + ".");
                List<User> customers = userService.getCustomers(null);
                request.setAttribute("customers", customers);
                request.setAttribute("totalCustomers", customers.size());
                getServletContext()
                        .getRequestDispatcher("/WEB-INF/views/admin/customers.jsp")
                        .forward(request, response);
                return;
            }
            request.setAttribute("customer", customer);
            getServletContext()
                    .getRequestDispatcher("/WEB-INF/views/admin/customer-detail.jsp")
                    .forward(request, response);
            return;
        }

        String keyword = request.getParameter("keyword");
        List<User> customers = userService.getCustomers(keyword);
        request.setAttribute("customers", customers);
        request.setAttribute("keyword", keyword);
        request.setAttribute("totalCustomers", customers.size());
        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/admin/customers.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private int parsePositiveInt(String raw) {
        if (raw == null) {
            return -1;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
