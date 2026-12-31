package com.bookhub.dao;

import com.bookhub.model.Cart;
import com.bookhub.model.CartItem;
import com.bookhub.util.DBUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class CartItemDAO {
	public CartItemDAO() {
		
	}
	
	public static void insert(CartItem cartItem) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(cartItem);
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
