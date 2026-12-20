package com.bookhub.dao;

import com.bookhub.model.Specification;
import com.bookhub.util.DBUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class SpecificationDAO {
    public static void insert(Specification specification) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(specification);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
        } finally {
            em.close();
        }
    }

    public static void update(Specification specification) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.merge(specification);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
        } finally {
            em.close();
        }
    }

    public static void delete(Specification specification) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.remove(em.merge(specification));
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
        } finally {
            em.close();
        }
    }

    public static Specification selectSpecificationById(int specificationId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String qString = "select s from Specification s " +
                            "where s.specificationId = :specificationId";
            TypedQuery<Specification> q = em.createQuery(qString, Specification.class);
            return q.getSingleResult();
        } finally {
            em.close();
        }
    }

    public static List<Specification> selectSpecificationsByBook(int bookId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "select s from Specification s "
                    + "where s.book.id = :bookId";

            TypedQuery<Specification> q =
                    em.createQuery(qString, Specification.class);

            q.setParameter("bookId", bookId);

            return q.getResultList();
        } finally {
            em.close();
        }
    }
}
