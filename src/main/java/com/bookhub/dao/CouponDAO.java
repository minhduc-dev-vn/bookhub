package com.bookhub.dao;

import com.bookhub.model.Coupon;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;

public class CouponDAO {

    public static void insert(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            em.persist(coupon);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể thêm mã giảm giá.", e);
        } finally {
            em.close();
        }
    }

    public static void update(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            em.merge(coupon);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể cập nhật mã giảm giá.", e);
        } finally {
            em.close();
        }
    }

    public static void delete(Coupon coupon) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            Coupon managed = em.find(Coupon.class, coupon.getCouponId());
            if (managed != null) {
                em.remove(managed);
            }
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể xóa mã giảm giá.", e);
        } finally {
            em.close();
        }
    }

    public static Coupon selectById(int couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(Coupon.class, couponId);
        } finally {
            em.close();
        }
    }

    public static List<Coupon> selectAllCoupons() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT c FROM Coupon c ORDER BY c.couponId DESC";
            return em.createQuery(jpql, Coupon.class).getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Coupon> selectAvailableCoupons() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT c FROM Coupon c "
                    + "WHERE c.expireDate >= :today "
                    + "AND (c.usageLimit = 0 OR c.usedCount < c.usageLimit) "
                    + "ORDER BY c.expireDate ASC, c.couponId DESC";
            TypedQuery<Coupon> q = em.createQuery(jpql, Coupon.class);
            q.setParameter("today", LocalDate.now());
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<Coupon> searchCoupons(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return selectAllCoupons();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT c FROM Coupon c "
                    + "WHERE CAST(c.couponId AS string) LIKE :kw "
                    + "OR LOWER(COALESCE(c.description, '')) LIKE :kw "
                    + "OR LOWER(c.discountType) LIKE :kw "
                    + "ORDER BY c.couponId DESC";
            TypedQuery<Coupon> q = em.createQuery(jpql, Coupon.class);
            q.setParameter("kw", "%" + keyword.trim().toLowerCase() + "%");
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static long countUserUsageInOrders(int userId, int couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String orderTable = resolveOrderTableWithCoupon(em);
            if (orderTable == null) {
                return 0L;
            }
            String sql = "SELECT COUNT(*) FROM " + orderTable
                    + " WHERE user_id = :userId AND coupon_id = :couponId"
                    + " AND COALESCE(status, '') <> 'CANCELLED'";
            Query q = em.createNativeQuery(sql);
            q.setParameter("userId", userId);
            q.setParameter("couponId", couponId);
            Number result = (Number) q.getSingleResult();
            return result != null ? result.longValue() : 0L;
        } finally {
            em.close();
        }
    }

    public static long countAllOrdersUsingCoupon(int couponId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String orderTable = resolveOrderTableWithCoupon(em);
            if (orderTable == null) {
                return 0L;
            }
            String sql = "SELECT COUNT(*) FROM " + orderTable + " WHERE coupon_id = :couponId";
            Query q = em.createNativeQuery(sql);
            q.setParameter("couponId", couponId);
            Number result = (Number) q.getSingleResult();
            return result != null ? result.longValue() : 0L;
        } finally {
            em.close();
        }
    }

    private static String resolveOrderTableWithCoupon(EntityManager em) {
        if (hasColumn(em, "orders", "coupon_id")) {
            return "orders";
        }
        if (hasColumn(em, "order", "coupon_id")) {
            return "\"order\"";
        }
        return null;
    }

    private static boolean hasColumn(EntityManager em, String tableName, String columnName) {
        String sql = "SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema = 'public' AND table_name = :tableName AND column_name = :columnName";
        Query q = em.createNativeQuery(sql);
        q.setParameter("tableName", tableName);
        q.setParameter("columnName", columnName);
        Number count = (Number) q.getSingleResult();
        return count != null && count.longValue() > 0;
    }
}
