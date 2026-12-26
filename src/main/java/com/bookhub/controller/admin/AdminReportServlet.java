package com.bookhub.controller.admin;

import com.bookhub.dao.ReportDAO.BusinessReportData;
import com.bookhub.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet(name = "AdminReportServlet", urlPatterns = {"/admin/reports"})
public class AdminReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        LocalDate toDate = parseOptionalDate(request.getParameter("toDate"), LocalDate.now());
        LocalDate fromDate = parseOptionalDate(request.getParameter("fromDate"), toDate.minusDays(29));

        ReportService reportService = new ReportService();
        BusinessReportData report = reportService.getBusinessReport(fromDate, toDate);

        String exportFormat = request.getParameter("export");
        String fileBase = "bookhub-report-" + report.getFromDate() + "-to-" + report.getToDate();

        if ("excel".equalsIgnoreCase(exportFormat)) {
            byte[] excelBytes = reportService.exportReportToExcelXml(report);
            response.setContentType("application/vnd.ms-excel; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileBase + ".xls\"");
            response.setContentLength(excelBytes.length);
            response.getOutputStream().write(excelBytes);
            return;
        }

        if ("pdf".equalsIgnoreCase(exportFormat)) {
            byte[] pdfBytes = reportService.exportReportToPdf(report);
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileBase + ".pdf\"");
            response.setContentLength(pdfBytes.length);
            response.getOutputStream().write(pdfBytes);
            return;
        }

        response.setCharacterEncoding("UTF-8");
        request.setAttribute("report", report);
        request.setAttribute("fromDate", report.getFromDate().toString());
        request.setAttribute("toDate", report.getToDate().toString());
        getServletContext()
                .getRequestDispatcher("/WEB-INF/views/admin/reports.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private LocalDate parseOptionalDate(String raw, LocalDate fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return fallback;
        }
    }
}
