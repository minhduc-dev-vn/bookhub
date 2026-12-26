package com.bookhub.dao;

import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class UserDAO {

    public static void insert(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            em.persist(user);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể tạo tài khoản người dùng.", e);
        } finally {
            em.close();
        }
    }

    public static void update(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            em.merge(user);
            trans.commit();
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            throw new RuntimeException("Không thể cập nhật thông tin người dùng.", e);
        } finally {
            em.close();
        }
    }

    public static User selectById(int userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return em.find(User.class, userId);
        } finally {
            em.close();
        }
    }

    public static User selectByUsername(String username) {
        if (username == null) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:username)";
            TypedQuery<User> q = em.createQuery(jpql, User.class);
            q.setParameter("username", username.trim());
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static User selectByEmail(String email) {
        if (email == null) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)";
            TypedQuery<User> q = em.createQuery(jpql, User.class);
            q.setParameter("email", email.trim());
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static User selectByUsernameOrEmail(String identifier) {
        if (identifier == null) {
            return null;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT u FROM User u "
                    + "WHERE LOWER(u.username) = LOWER(:identifier) "
                    + "OR LOWER(u.email) = LOWER(:identifier)";
            TypedQuery<User> q = em.createQuery(jpql, User.class);
            q.setParameter("identifier", identifier.trim());
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static boolean usernameExists(String username) {
        return selectByUsername(username) != null;
    }

    public static boolean emailExists(String email) {
        return selectByEmail(email) != null;
    }

    public static boolean emailExistsForOtherUser(String email, int excludeUserId) {
        if (email == null) {
            return false;
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(u) FROM User u "
                    + "WHERE LOWER(u.email) = LOWER(:email) AND u.userId <> :userId";
            TypedQuery<Long> q = em.createQuery(jpql, Long.class);
            q.setParameter("email", email.trim());
            q.setParameter("userId", excludeUserId);
            Long count = q.getSingleResult();
            return count != null && count > 0;
        } finally {
            em.close();
        }
    }

    public static List<User> selectAllCustomers() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT u FROM User u WHERE u.role = :role ORDER BY u.userId DESC";
            TypedQuery<User> q = em.createQuery(jpql, User.class);
            q.setParameter("role", UserRole.CUSTOMER);
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static List<User> searchCustomers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return selectAllCustomers();
        }
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT u FROM User u "
                    + "WHERE u.role = :role AND ("
                    + "LOWER(u.fullName) LIKE :kw "
                    + "OR LOWER(u.username) LIKE :kw "
                    + "OR LOWER(u.email) LIKE :kw "
                    + "OR LOWER(COALESCE(u.phone, '')) LIKE :kw"
                    + ") ORDER BY u.userId DESC";
            TypedQuery<User> q = em.createQuery(jpql, User.class);
            q.setParameter("role", UserRole.CUSTOMER);
            q.setParameter("kw", "%" + keyword.trim().toLowerCase() + "%");
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public static long countCustomers() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String jpql = "SELECT COUNT(u) FROM User u WHERE u.role = :role";
            TypedQuery<Long> q = em.createQuery(jpql, Long.class);
            q.setParameter("role", UserRole.CUSTOMER);
            Long count = q.getSingleResult();
            return count != null ? count : 0L;
        } finally {
            em.close();
        }
    }
}
