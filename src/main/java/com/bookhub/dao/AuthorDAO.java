package com.bookhub.dao;

import com.bookhub.model.Author;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class AuthorDAO {
    public static void insert(Author author) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(author);
            trans.commit();
        }
        catch(Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        }
        finally {
            em.close();
        }
    }

    public static void update(Author author) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(author);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void delete(Author author) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        trans.begin();
        try {
            trans.begin();
            em.remove(em.merge(author));
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Author selectById(int authorId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select a from Author a " +
                    "where a.authorId = :authorId";
            TypedQuery<Author> q = em.createQuery(qString, Author.class);
            q.setParameter("authorId", authorId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static List<Author> selectAllAuthors() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "SELECT a FROM Author a";
            TypedQuery<Author> q = em.createQuery(qString, Author.class);
            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
