package com.bookhub.dao;

import com.bookhub.model.Book;
import com.bookhub.model.Cart;
import com.bookhub.model.User;
import com.bookhub.util.DBUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class CartDAO {
	public CartDAO() {
		
	}
	
	public static Cart selectByUser(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            String query = "select c from Cart c " +
                            "left join fetch c.cartItems ci" +
                            "left join fetch c.book" +
                            "where b.bookId = :bookId";
            TypedQuery<Cart> q = em.createQuery(query, Cart.class);
            q.setParameter("userId", user.getUserId());
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }
	
	public static void insert(Cart cart) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(cart);
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
	
}
