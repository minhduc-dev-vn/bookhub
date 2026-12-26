package com.bookhub.dao;

import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public static final int LOW_STOCK_THRESHOLD = 5;

    public static class RecentOrderSummary implements Serializable {
        private final int orderId;
        private final String customerName;
        private final String orderTimeFormatted;
        private final BigDecimal totalAmount;
        private final String status;
        private final String paymentStatus;

        public RecentOrderSummary(int orderId,
                                  String customerName,
                                  String orderTimeFormatted,
                                  BigDecimal totalAmount,
                                  String status,
                                  String paymentStatus) {
            this.orderId = orderId;
            this.customerName = customerName;
            this.orderTimeFormatted = orderTimeFormatted;
            this.totalAmount = totalAmount;
            this.status = status;
            this.paymentStatus = paymentStatus;
        }

        public int getOrderId() {
            return orderId;
        }

        public String getCustomerName() {
            return customerName;
        }

        public String getOrderTimeFormatted() {
            return orderTimeFormatted;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public String getStatus() {
            return status;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }
    }

    public static class LowStockBookSummary implements Serializable {
        private final int bookId;
        private final String isbn;
        private final String title;
        private final BigDecimal price;
        private final int stockQuantity;

        public LowStockBookSummary(int bookId, String isbn, String title, BigDecimal price, int stockQuantity) {
            this.bookId = bookId;
            this.isbn = isbn;
            this.title = title;
            this.price = price;
            this.stockQuantity = stockQuantity;
        }

        public int getBookId() {
            return bookId;
        }

        public String getIsbn() {
            return isbn;
        }

        public String getTitle() {
            return title;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public int getStockQuantity() {
            return stockQuantity;
        }
    }

    public static class DailyRevenueRow implements Serializable {
        private final LocalDate reportDate;
        private final long totalOrders;
        private final long completedPaidOrders;
        private final long cancelledOrders;
        private final BigDecimal actualRevenue;

        public DailyRevenueRow(LocalDate reportDate,
                               long totalOrders,
                               long completedPaidOrders,
                               long cancelledOrders,
                               BigDecimal actualRevenue) {
            this.reportDate = reportDate;
            this.totalOrders = totalOrders;
            this.completedPaidOrders = completedPaidOrders;
            this.cancelledOrders = cancelledOrders;
            this.actualRevenue = actualRevenue;
        }

        public LocalDate getReportDate() {
            return reportDate;
        }

        public long getTotalOrders() {
            return totalOrders;
        }

        public long getCompletedPaidOrders() {
            return completedPaidOrders;
        }

        public long getCancelledOrders() {
            return cancelledOrders;
        }

        public BigDecimal getActualRevenue() {
            return actualRevenue;
        }
    }

    public static class DashboardMetrics implements Serializable {
        private long pendingOrdersCount;
        private long todayOrdersCount;
        private BigDecimal todayRevenue = BigDecimal.ZERO;
        private long totalBooksCount;
        private long lowStockCount;
        private long totalCustomersCount;
        private long activeCouponsCount;
        private List<RecentOrderSummary> recentOrders = new ArrayList<>();
        private List<LowStockBookSummary> lowStockBooks = new ArrayList<>();

        public long getPendingOrdersCount() {
            return pendingOrdersCount;
        }

        public void setPendingOrdersCount(long pendingOrdersCount) {
            this.pendingOrdersCount = pendingOrdersCount;
        }

        public long getTodayOrdersCount() {
            return todayOrdersCount;
        }

        public void setTodayOrdersCount(long todayOrdersCount) {
            this.todayOrdersCount = todayOrdersCount;
        }

        public BigDecimal getTodayRevenue() {
            return todayRevenue;
        }

        public void setTodayRevenue(BigDecimal todayRevenue) {
            this.todayRevenue = todayRevenue;
        }

        public long getTotalBooksCount() {
            return totalBooksCount;
        }

        public void setTotalBooksCount(long totalBooksCount) {
            this.totalBooksCount = totalBooksCount;
        }

        public long getLowStockCount() {
            return lowStockCount;
        }

        public void setLowStockCount(long lowStockCount) {
            this.lowStockCount = lowStockCount;
        }

        public long getTotalCustomersCount() {
            return totalCustomersCount;
        }

        public void setTotalCustomersCount(long totalCustomersCount) {
            this.totalCustomersCount = totalCustomersCount;
        }

        public long getActiveCouponsCount() {
            return activeCouponsCount;
        }

        public void setActiveCouponsCount(long activeCouponsCount) {
            this.activeCouponsCount = activeCouponsCount;
        }

        public List<RecentOrderSummary> getRecentOrders() {
            return recentOrders;
        }

        public void setRecentOrders(List<RecentOrderSummary> recentOrders) {
            this.recentOrders = recentOrders;
        }

        public List<LowStockBookSummary> getLowStockBooks() {
            return lowStockBooks;
        }

        public void setLowStockBooks(List<LowStockBookSummary> lowStockBooks) {
            this.lowStockBooks = lowStockBooks;
        }
    }

    public static class BusinessReportData implements Serializable {
        private LocalDate fromDate;
        private LocalDate toDate;
        private long totalOrders;
        private long pendingOrders;
        private long completedOrders;
        private long cancelledOrders;
        private long paidCompletedOrders;
        private BigDecimal actualRevenue = BigDecimal.ZERO;
        private long totalBooks;
        private long totalStockUnits;
        private long lowStockBooksCount;
        private long totalCustomers;
        private List<DailyRevenueRow> dailyRows = new ArrayList<>();
        private List<LowStockBookSummary> lowStockBooks = new ArrayList<>();

        public LocalDate getFromDate() {
            return fromDate;
        }

        public void setFromDate(LocalDate fromDate) {
            this.fromDate = fromDate;
        }

        public LocalDate getToDate() {
            return toDate;
        }

        public void setToDate(LocalDate toDate) {
            this.toDate = toDate;
        }

        public long getTotalOrders() {
            return totalOrders;
        }

        public void setTotalOrders(long totalOrders) {
            this.totalOrders = totalOrders;
        }

        public long getPendingOrders() {
            return pendingOrders;
        }

        public void setPendingOrders(long pendingOrders) {
            this.pendingOrders = pendingOrders;
        }

        public long getCompletedOrders() {
            return completedOrders;
        }

        public void setCompletedOrders(long completedOrders) {
            this.completedOrders = completedOrders;
        }

        public long getCancelledOrders() {
            return cancelledOrders;
        }

        public void setCancelledOrders(long cancelledOrders) {
            this.cancelledOrders = cancelledOrders;
        }

        public long getPaidCompletedOrders() {
            return paidCompletedOrders;
        }

        public void setPaidCompletedOrders(long paidCompletedOrders) {
            this.paidCompletedOrders = paidCompletedOrders;
        }

        public BigDecimal getActualRevenue() {
            return actualRevenue;
        }

        public void setActualRevenue(BigDecimal actualRevenue) {
            this.actualRevenue = actualRevenue;
        }

        public long getTotalBooks() {
            return totalBooks;
        }

        public void setTotalBooks(long totalBooks) {
            this.totalBooks = totalBooks;
        }

        public long getTotalStockUnits() {
            return totalStockUnits;
        }

        public void setTotalStockUnits(long totalStockUnits) {
            this.totalStockUnits = totalStockUnits;
        }

        public long getLowStockBooksCount() {
            return lowStockBooksCount;
        }

        public void setLowStockBooksCount(long lowStockBooksCount) {
            this.lowStockBooksCount = lowStockBooksCount;
        }

        public long getTotalCustomers() {
            return totalCustomers;
        }

        public void setTotalCustomers(long totalCustomers) {
            this.totalCustomers = totalCustomers;
        }

        public List<DailyRevenueRow> getDailyRows() {
            return dailyRows;
        }

        public void setDailyRows(List<DailyRevenueRow> dailyRows) {
            this.dailyRows = dailyRows;
        }

        public List<LowStockBookSummary> getLowStockBooks() {
            return lowStockBooks;
        }

        public void setLowStockBooks(List<LowStockBookSummary> lowStockBooks) {
            this.lowStockBooks = lowStockBooks;
        }
    }

    public static DashboardMetrics loadDashboardMetrics() {
        DashboardMetrics metrics = new DashboardMetrics();
        metrics.setTotalCustomersCount(UserDAO.countCustomers());
        metrics.setActiveCouponsCount(CouponDAO.selectAvailableCoupons().size());

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String orderTable = resolveOrderTable(em);
            boolean hasPayment = tableExists(em, "payment");
            boolean hasBook = tableExists(em, "book");

            if (orderTable != null) {
                metrics.setPendingOrdersCount(queryLong(
                        em,
                        "SELECT COUNT(*) FROM " + orderTable + " WHERE status = 'PENDING'"
                ));

                LocalDate today = LocalDate.now();
                Query todayCountQ = em.createNativeQuery(
                        "SELECT COUNT(*) FROM " + orderTable + " WHERE CAST(order_date AS DATE) = :today"
                );
                todayCountQ.setParameter("today", Date.valueOf(today));
                metrics.setTodayOrdersCount(toLong(todayCountQ.getSingleResult()));

                if (hasPayment) {
                    // QD14: Doanh thu thực tế chỉ tính đơn không bị hủy và có PaymentStatus = COMPLETED
                    String revSql = "SELECT COALESCE(SUM(o.total_amount), 0) "
                            + "FROM " + orderTable + " o "
                            + "JOIN payment p ON p.order_id = o.order_id "
                            + "WHERE o.status <> 'CANCELLED' "
                            + "AND p.payment_status = 'COMPLETED' "
                            + "AND CAST(COALESCE(p.paid_at, o.order_date) AS DATE) = :today";
                    Query revQ = em.createNativeQuery(revSql);
                    revQ.setParameter("today", Date.valueOf(today));
                    metrics.setTodayRevenue(toBigDecimal(revQ.getSingleResult()));
                }

                metrics.setRecentOrders(fetchRecentOrders(em, orderTable, hasPayment, 6));
            }

            if (hasBook) {
                metrics.setTotalBooksCount(queryLong(em, "SELECT COUNT(*) FROM book"));
                Query lowCountQ = em.createNativeQuery(
                        "SELECT COUNT(*) FROM book WHERE stock_quantity <= :threshold"
                );
                lowCountQ.setParameter("threshold", LOW_STOCK_THRESHOLD);
                metrics.setLowStockCount(toLong(lowCountQ.getSingleResult()));

                metrics.setLowStockBooks(fetchLowStockBooks(em, 10));
            }

            return metrics;
        } finally {
            em.close();
        }
    }

    public static BusinessReportData loadBusinessReport(LocalDate fromDate, LocalDate toDate) {
        BusinessReportData data = new BusinessReportData();
        data.setFromDate(fromDate);
        data.setToDate(toDate);
        data.setTotalCustomers(UserDAO.countCustomers());

        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String orderTable = resolveOrderTable(em);
            boolean hasPayment = tableExists(em, "payment");
            boolean hasBook = tableExists(em, "book");

            if (orderTable != null) {
                Date sqlFrom = Date.valueOf(fromDate);
                Date sqlTo = Date.valueOf(toDate);

                String summarySql = "SELECT "
                        + "COUNT(*), "
                        + "COALESCE(SUM(CASE WHEN o.status = 'PENDING' THEN 1 ELSE 0 END), 0), "
                        + "COALESCE(SUM(CASE WHEN o.status = 'COMPLETED' THEN 1 ELSE 0 END), 0), "
                        + "COALESCE(SUM(CASE WHEN o.status = 'CANCELLED' THEN 1 ELSE 0 END), 0) "
                        + "FROM " + orderTable + " o "
                        + "WHERE CAST(o.order_date AS DATE) BETWEEN :fromDate AND :toDate";
                Query sumQ = em.createNativeQuery(summarySql);
                sumQ.setParameter("fromDate", sqlFrom);
                sumQ.setParameter("toDate", sqlTo);
                Object[] row = (Object[]) sumQ.getSingleResult();
                if (row != null) {
                    data.setTotalOrders(toLong(row[0]));
                    data.setPendingOrders(toLong(row[1]));
                    data.setCompletedOrders(toLong(row[2]));
                    data.setCancelledOrders(toLong(row[3]));
                }

                if (hasPayment) {
                    // QD14: Phân biệt trạng thái đơn hàng và trạng thái thanh toán (chỉ tính đơn không hủy & COMPLETED)
                    String revSql = "SELECT COUNT(*), COALESCE(SUM(o.total_amount), 0) "
                            + "FROM " + orderTable + " o "
                            + "JOIN payment p ON p.order_id = o.order_id "
                            + "WHERE CAST(o.order_date AS DATE) BETWEEN :fromDate AND :toDate "
                            + "AND o.status <> 'CANCELLED' "
                            + "AND p.payment_status = 'COMPLETED'";
                    Query revQ = em.createNativeQuery(revSql);
                    revQ.setParameter("fromDate", sqlFrom);
                    revQ.setParameter("toDate", sqlTo);
                    Object[] revRow = (Object[]) revQ.getSingleResult();
                    if (revRow != null) {
                        data.setPaidCompletedOrders(toLong(revRow[0]));
                        data.setActualRevenue(toBigDecimal(revRow[1]));
                    }

                    String dailySql = "SELECT "
                            + "CAST(o.order_date AS DATE) AS report_day, "
                            + "COUNT(*) AS total_orders, "
                            + "COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' AND p.payment_status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS paid_orders, "
                            + "COALESCE(SUM(CASE WHEN o.status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelled_orders, "
                            + "COALESCE(SUM(CASE WHEN o.status <> 'CANCELLED' AND p.payment_status = 'COMPLETED' THEN o.total_amount ELSE 0 END), 0) AS actual_rev "
                            + "FROM " + orderTable + " o "
                            + "LEFT JOIN payment p ON p.order_id = o.order_id "
                            + "WHERE CAST(o.order_date AS DATE) BETWEEN :fromDate AND :toDate "
                            + "GROUP BY CAST(o.order_date AS DATE) "
                            + "ORDER BY report_day DESC";
                    Query dailyQ = em.createNativeQuery(dailySql);
                    dailyQ.setParameter("fromDate", sqlFrom);
                    dailyQ.setParameter("toDate", sqlTo);
                    @SuppressWarnings("unchecked")
                    List<Object[]> rows = dailyQ.getResultList();
                    List<DailyRevenueRow> dailyList = new ArrayList<>();
                    for (Object[] r : rows) {
                        LocalDate day = (r[0] instanceof Date)
                                ? ((Date) r[0]).toLocalDate()
                                : LocalDate.parse(r[0].toString());
                        dailyList.add(new DailyRevenueRow(
                                day,
                                toLong(r[1]),
                                toLong(r[2]),
                                toLong(r[3]),
                                toBigDecimal(r[4])
                        ));
                    }
                    data.setDailyRows(dailyList);
                }
            }

            if (hasBook) {
                Object[] bookSummary = (Object[]) em.createNativeQuery(
                        "SELECT COUNT(*), COALESCE(SUM(stock_quantity), 0) FROM book"
                ).getSingleResult();
                if (bookSummary != null) {
                    data.setTotalBooks(toLong(bookSummary[0]));
                    data.setTotalStockUnits(toLong(bookSummary[1]));
                }
                List<LowStockBookSummary> lowStock = fetchLowStockBooks(em, 50);
                data.setLowStockBooksCount(lowStock.size());
                data.setLowStockBooks(lowStock);
            }

            return data;
        } finally {
            em.close();
        }
    }

    private static List<RecentOrderSummary> fetchRecentOrders(EntityManager em,
                                                              String orderTable,
                                                              boolean hasPayment,
                                                              int limit) {
        String sql;
        if (hasPayment) {
            sql = "SELECT o.order_id, COALESCE(o.recipient_name, u.full_name, 'Khách hàng'), "
                    + "o.order_date, COALESCE(o.total_amount, 0), COALESCE(o.status, 'PENDING'), "
                    + "COALESCE(p.payment_status, 'PENDING') "
                    + "FROM " + orderTable + " o "
                    + "LEFT JOIN users u ON u.user_id = o.user_id "
                    + "LEFT JOIN payment p ON p.order_id = o.order_id "
                    + "ORDER BY o.order_date DESC, o.order_id DESC";
        } else {
            sql = "SELECT o.order_id, COALESCE(o.recipient_name, u.full_name, 'Khách hàng'), "
                    + "o.order_date, COALESCE(o.total_amount, 0), COALESCE(o.status, 'PENDING'), "
                    + "'PENDING' "
                    + "FROM " + orderTable + " o "
                    + "LEFT JOIN users u ON u.user_id = o.user_id "
                    + "ORDER BY o.order_date DESC, o.order_id DESC";
        }

        Query q = em.createNativeQuery(sql);
        q.setMaxResults(limit);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy");
        List<RecentOrderSummary> list = new ArrayList<>();
        for (Object[] r : rows) {
            String timeText = "";
            if (r[2] instanceof Timestamp) {
                LocalDateTime dt = ((Timestamp) r[2]).toLocalDateTime();
                timeText = dt.format(fmt);
            } else if (r[2] != null) {
                timeText = r[2].toString();
            }
            list.add(new RecentOrderSummary(
                    (int) toLong(r[0]),
                    r[1] != null ? r[1].toString() : "Khách hàng",
                    timeText,
                    toBigDecimal(r[3]),
                    r[4] != null ? r[4].toString() : "PENDING",
                    r[5] != null ? r[5].toString() : "PENDING"
            ));
        }
        return list;
    }

    private static List<LowStockBookSummary> fetchLowStockBooks(EntityManager em, int limit) {
        String sql = "SELECT book_id, COALESCE(isbn, ''), title, COALESCE(price, 0), stock_quantity "
                + "FROM book WHERE stock_quantity <= :threshold "
                + "ORDER BY stock_quantity ASC, book_id ASC";
        Query q = em.createNativeQuery(sql);
        q.setParameter("threshold", LOW_STOCK_THRESHOLD);
        q.setMaxResults(limit);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        List<LowStockBookSummary> list = new ArrayList<>();
        for (Object[] r : rows) {
            list.add(new LowStockBookSummary(
                    (int) toLong(r[0]),
                    r[1] != null ? r[1].toString() : "",
                    r[2] != null ? r[2].toString() : "",
                    toBigDecimal(r[3]),
                    (int) toLong(r[4])
            ));
        }
        return list;
    }

    private static String resolveOrderTable(EntityManager em) {
        if (tableExists(em, "orders")) {
            return "orders";
        }
        if (tableExists(em, "order")) {
            return "\"order\"";
        }
        return null;
    }

    private static boolean tableExists(EntityManager em, String tableName) {
        String sql = "SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema = 'public' AND table_name = :tableName";
        Query q = em.createNativeQuery(sql);
        q.setParameter("tableName", tableName);
        Number count = (Number) q.getSingleResult();
        return count != null && count.longValue() > 0;
    }

    private static long queryLong(EntityManager em, String sql) {
        Object res = em.createNativeQuery(sql).getSingleResult();
        return toLong(res);
    }

    private static long toLong(Object val) {
        return (val instanceof Number) ? ((Number) val).longValue() : 0L;
    }

    private static BigDecimal toBigDecimal(Object val) {
        if (val instanceof BigDecimal) {
            return (BigDecimal) val;
        }
        if (val instanceof Number) {
            return BigDecimal.valueOf(((Number) val).doubleValue());
        }
        return BigDecimal.ZERO;
    }
}
