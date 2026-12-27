package com.bookhub.dao;

import com.bookhub.model.Review;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class ReviewDAO {

    public static void insert(Review review) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            em.persist(review);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể lưu đánh giá sách.", e);
        } finally {
            em.close();
        }
    }

    public static void update(Review review) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            em.merge(review);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể cập nhật đánh giá sách.", e);
        } finally {
            em.close();
        }
    }

    public static Review selectById(int reviewId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT r FROM Review r "
                    + "JOIN FETCH r.user "
                    + "JOIN FETCH r.book "
                    + "WHERE r.reviewId = :reviewId";
            TypedQuery<Review> q = em.createQuery(jpql, Review.class);
            q.setParameter("reviewId", reviewId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static List<Review> selectByBook(int bookId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT r FROM Review r "
                    + "JOIN FETCH r.user "
                    + "WHERE r.book.bookId = :bookId "
                    + "ORDER BY r.likeCount DESC, r.reviewId DESC";
            TypedQuery<Review> q = em.createQuery(jpql, Review.class);
            q.setParameter("bookId", bookId);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static Review selectByUserAndBook(int userId, int bookId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT r FROM Review r "
                    + "JOIN FETCH r.user "
                    + "JOIN FETCH r.book "
                    + "WHERE r.user.userId = :userId AND r.book.bookId = :bookId";
            TypedQuery<Review> q = em.createQuery(jpql, Review.class);
            q.setParameter("userId", userId);
            q.setParameter("bookId", bookId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static long countByBook(int bookId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(r) FROM Review r WHERE r.book.bookId = :bookId";
            TypedQuery<Long> q = em.createQuery(jpql, Long.class);
            q.setParameter("bookId", bookId);
            Long count = q.getSingleResult();
            return count != null ? count : 0L;
        } finally {
            em.close();
        }
    }

    public static double averageScoreByBook(int bookId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT AVG(r.score) FROM Review r WHERE r.book.bookId = :bookId";
            TypedQuery<Double> q = em.createQuery(jpql, Double.class);
            q.setParameter("bookId", bookId);
            Double avg = q.getSingleResult();
            return avg != null ? avg : 0.0;
        } finally {
            em.close();
        }
    }

    public static Review adjustLikeCount(int reviewId, int delta) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            Review managed = em.find(Review.class, reviewId, LockModeType.PESSIMISTIC_WRITE);
            if (managed == null) {
                trans.rollback();
                return null;
            }
            int updatedLikes = Math.max(0, managed.getLikeCount() + delta);
            managed.setLikeCount(updatedLikes);
            trans.commit();
            return managed;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể cập nhật lượt thích đánh giá.", e);
        } finally {
            em.close();
        }
    }
}
