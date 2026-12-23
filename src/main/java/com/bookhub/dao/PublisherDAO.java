package com.bookhub.dao;

import com.bookhub.model.Publisher;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class PublisherDAO {
    public static void insert(Publisher publisher) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            em.persist(publisher);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void update(Publisher publisher) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            em.merge(publisher);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static void delete(Publisher publisher) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            em.remove(em.merge(publisher));
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public static Publisher selectById(int publisherId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select p from Publisher p " +
                    "where p.publisherId = :publisherId";
            TypedQuery<Publisher> q = em.createQuery(qString, Publisher.class);
            q.setParameter("publisherId", publisherId);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public static List<Publisher> selectAllPublishers() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select p from Publisher p";
            return em.createQuery(qString, Publisher.class).getResultList();
        } finally {
            em.close();
        }
    }
}
