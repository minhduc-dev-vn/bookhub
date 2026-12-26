package com.bookhub.service;

import com.bookhub.dao.ReportDAO;
import com.bookhub.dao.ReportDAO.BusinessReportData;
import com.bookhub.dao.ReportDAO.DailyRevenueRow;
import com.bookhub.dao.ReportDAO.DashboardMetrics;
import com.bookhub.dao.ReportDAO.LowStockBookSummary;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private static final DateTimeFormatter VN_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public DashboardMetrics getDashboardMetrics() {
        return ReportDAO.loadDashboardMetrics();
    }

    public BusinessReportData getBusinessReport(LocalDate fromDate, LocalDate toDate) {
        LocalDate end = (toDate != null) ? toDate : LocalDate.now();
        LocalDate start = (fromDate != null) ? fromDate : end.minusDays(29);
        if (start.isAfter(end)) {
            LocalDate temp = start;
            start = end;
            end = temp;
        }
        return ReportDAO.loadBusinessReport(start, end);
    }

    /**
     * Xuất báo cáo thống kê ra định dạng Excel SpreadsheetML (.xls) chuẩn UTF-8 tiếng Việt,
     * đảm bảo dữ liệu đồng nhất 100% với báo cáo hiển thị trên hệ thống (QD23).
     */
    public byte[] exportReportToExcelXml(BusinessReportData report) {
        DecimalFormat moneyFmt = new DecimalFormat("#,##0");
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
        sb.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"\n");
        sb.append(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
        sb.append(" <Styles>\n");
        sb.append("  <Style ss:ID=\"Title\"><Font ss:Bold=\"1\" ss:Size=\"14\" ss:Color=\"#C8202B\"/></Style>\n");
        sb.append("  <Style ss:ID=\"Header\"><Font ss:Bold=\"1\" ss:Color=\"#FFFFFF\"/><Interior ss:Color=\"#C8202B\" ss:Pattern=\"Solid\"/></Style>\n");
        sb.append("  <Style ss:ID=\"Bold\"><Font ss:Bold=\"1\"/></Style>\n");
        sb.append(" </Styles>\n");

        sb.append(" <Worksheet ss:Name=\"BaoCaoDoanhThu\">\n  <Table>\n");
        appendExcelRow(sb, "Title", "BÁO CÁO THỐNG KÊ HOẠT ĐỘNG KINH DOANH - BOOKHUB");
        appendExcelRow(sb, "Bold",
                "Kỳ báo cáo: " + report.getFromDate().format(VN_DATE_FMT)
                        + " - " + report.getToDate().format(VN_DATE_FMT));
        appendExcelRow(sb, null, "");

        appendExcelRow(sb, "Header", "Chỉ số tổng hợp", "Giá trị");
        appendExcelRow(sb, null, "Tổng số đơn hàng trong kỳ", String.valueOf(report.getTotalOrders()));
        appendExcelRow(sb, null, "Đơn chờ xác nhận (PENDING)", String.valueOf(report.getPendingOrders()));
        appendExcelRow(sb, null, "Đơn hoàn thành (COMPLETED)", String.valueOf(report.getCompletedOrders()));
        appendExcelRow(sb, null, "Đơn đã hủy (CANCELLED)", String.valueOf(report.getCancelledOrders()));
        appendExcelRow(sb, null, "Đơn đã thanh toán hợp lệ (Payment COMPLETED)", String.valueOf(report.getPaidCompletedOrders()));
        appendExcelRow(sb, "Bold", "Doanh thu thực tế (VNĐ - QD14)", moneyFmt.format(report.getActualRevenue()));
        appendExcelRow(sb, null, "Tổng số khách hàng", String.valueOf(report.getTotalCustomers()));
        appendExcelRow(sb, null, "Tổng đầu sách / Tổng bản sách tồn", report.getTotalBooks() + " / " + report.getTotalStockUnits());
        appendExcelRow(sb, null, "");

        appendExcelRow(sb, "Header", "Ngày", "Tổng số đơn", "Đơn đã thu tiền", "Đơn đã hủy", "Doanh thu thực tế (VNĐ)");
        for (DailyRevenueRow row : report.getDailyRows()) {
            appendExcelRow(sb, null,
                    row.getReportDate().format(VN_DATE_FMT),
                    String.valueOf(row.getTotalOrders()),
                    String.valueOf(row.getCompletedPaidOrders()),
                    String.valueOf(row.getCancelledOrders()),
                    moneyFmt.format(row.getActualRevenue()));
        }

        if (!report.getLowStockBooks().isEmpty()) {
            appendExcelRow(sb, null, "");
            appendExcelRow(sb, "Header", "Mã sách", "ISBN", "Tên sách cảnh báo tồn kho (<= 5)", "Giá bán (VNĐ)", "Tồn hiện tại");
            for (LowStockBookSummary b : report.getLowStockBooks()) {
                appendExcelRow(sb, null,
                        "BK-" + b.getBookId(),
                        b.getIsbn(),
                        b.getTitle(),
                        moneyFmt.format(b.getPrice()),
                        String.valueOf(b.getStockQuantity()));
            }
        }

        sb.append("  </Table>\n </Worksheet>\n</Workbook>\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Xuất báo cáo thống kê ra file PDF chuẩn 1.4 nhị phân (QD23) không phụ thuộc thư viện ngoài.
     */
    public byte[] exportReportToPdf(BusinessReportData report) {
        DecimalFormat moneyFmt = new DecimalFormat("#,##0");
        List<String> lines = new ArrayList<>();
        lines.add("BOOKHUB - BAO CAO THONG KE KINH DOANH");
        lines.add("Ky bao cao: " + report.getFromDate().format(VN_DATE_FMT)
                + " den " + report.getToDate().format(VN_DATE_FMT));
        lines.add("----------------------------------------------------------------------");
        lines.add("1. CHI SO TONG HOP (THEO QD13 & QD14)");
        lines.add("   - Tong so don hang trong ky        : " + report.getTotalOrders());
        lines.add("   - Don cho xac nhan (PENDING)       : " + report.getPendingOrders());
        lines.add("   - Don hoan thanh (COMPLETED)       : " + report.getCompletedOrders());
        lines.add("   - Don da huy (CANCELLED)           : " + report.getCancelledOrders());
        lines.add("   - Don thanh toan COMPLETED hop le  : " + report.getPaidCompletedOrders());
        lines.add("   - DOANH THU THUC TE (VND)          : " + moneyFmt.format(report.getActualRevenue()) + " VND");
        lines.add("   - Tong so khach hang               : " + report.getTotalCustomers());
        lines.add("   - Tong dau sach / Ton kho          : " + report.getTotalBooks() + " dau sach / " + report.getTotalStockUnits() + " cuon");
        lines.add("   - Sach canh bao ton kho (<= 5)     : " + report.getLowStockBooksCount() + " dau sach");
        lines.add("----------------------------------------------------------------------");
        lines.add("2. CHI TIET DOANH THU THEO NGAY");
        lines.add(String.format("%-14s | %-10s | %-12s | %-10s | %-16s",
                "Ngay", "Tong don", "Da thu tien", "Don huy", "Doanh thu (VND)"));
        lines.add("----------------------------------------------------------------------");

        if (report.getDailyRows().isEmpty()) {
            lines.add("Chua co phat sinh giao dich trong ky bao cao.");
        } else {
            int maxRows = Math.min(report.getDailyRows().size(), 22);
            for (int i = 0; i < maxRows; i++) {
                DailyRevenueRow r = report.getDailyRows().get(i);
                lines.add(String.format("%-14s | %-10d | %-12d | %-10d | %-16s",
                        r.getReportDate().format(VN_DATE_FMT),
                        r.getTotalOrders(),
                        r.getCompletedPaidOrders(),
                        r.getCancelledOrders(),
                        moneyFmt.format(r.getActualRevenue())));
            }
        }

        if (!report.getLowStockBooks().isEmpty()) {
            lines.add("----------------------------------------------------------------------");
            lines.add("3. CANH BAO TON KHO (TON <= 5 CUON)");
            int maxBooks = Math.min(report.getLowStockBooks().size(), 10);
            for (int i = 0; i < maxBooks; i++) {
                LowStockBookSummary b = report.getLowStockBooks().get(i);
                String safeTitle = toAscii(b.getTitle());
                if (safeTitle.length() > 38) {
                    safeTitle = safeTitle.substring(0, 35) + "...";
                }
                lines.add(String.format("BK-%-4d | %-40s | Ton: %d cuon",
                        b.getBookId(), safeTitle, b.getStockQuantity()));
            }
        }

        return buildSimplePdfDocument(lines);
    }

    private void appendExcelRow(StringBuilder sb, String styleId, String... cells) {
        sb.append("   <Row>\n");
        for (String cell : cells) {
            if (styleId != null) {
                sb.append("    <Cell ss:StyleID=\"").append(styleId).append("\">");
            } else {
                sb.append("    <Cell>");
            }
            sb.append("<Data ss:Type=\"String\">")
                    .append(escapeXml(cell != null ? cell : ""))
                    .append("</Data></Cell>\n");
        }
        sb.append("   </Row>\n");
    }

    private String escapeXml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private String toAscii(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        return normalized.replaceAll("[^\\x20-\\x7E]", "");
    }

    private byte[] buildSimplePdfDocument(List<String> lines) {
        StringBuilder stream = new StringBuilder();
        stream.append("BT\n/F1 10 Tf\n42 800 Td\n14 TL\n");
        for (String line : lines) {
            String escaped = toAscii(line)
                    .replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)");
            stream.append("(").append(escaped).append(") Tj T*\n");
        }
        stream.append("ET\n");
        byte[] contentBytes = stream.toString().getBytes(StandardCharsets.US_ASCII);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        writeAscii(out, "%PDF-1.4\n");

        offsets.add(out.size());
        writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier >>\nendobj\n");

        offsets.add(out.size());
        writeAscii(out, "5 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
        out.writeBytes(contentBytes);
        writeAscii(out, "\nendstream\nendobj\n");

        int xrefOffset = out.size();
        writeAscii(out, "xref\n0 6\n0000000000 65535 f \n");
        for (int off : offsets) {
            writeAscii(out, String.format("%010d 00000 n \n", off));
        }
        writeAscii(out, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private void writeAscii(ByteArrayOutputStream out, String text) {
        out.writeBytes(text.getBytes(StandardCharsets.US_ASCII));
    }
}
