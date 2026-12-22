package com.bookhub.controller.admin;

import com.bookhub.dao.ReportDAO.DashboardMetrics;
import com.bookhub.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/admin/dashboard", "/admin"})
public class DashboardServlet extends HttpServlet {

    private static final DateTimeFormatter VN_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        ReportService reportService = new ReportService();
        DashboardMetrics metrics = reportService.getDashboardMetrics();

        request.setAttribute("metrics", metrics);
        request.setAttribute("todayFormatted", LocalDate.now().format(VN_DATE_FMT));
        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
