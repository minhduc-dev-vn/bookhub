package com.bookhub.dao;

import com.bookhub.model.Book;
import com.bookhub.model.Category;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class CategoryDAO {
    public static void insert(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(category);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(category);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void delete(Category category) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.remove(em.merge(category));
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Category selectById(int categoryId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select c from Category c " +
                    "where c.categoryId = :categoryId";
            TypedQuery<Category> q = em.createQuery(qString, Category.class);
            q.setParameter("categoryId", categoryId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static List<Category> selectAllCategories() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "SELECT c FROM Category c";
            return em.createQuery(qString, Category.class).getResultList();
        } finally {
            em.close();
        }
    }
}
