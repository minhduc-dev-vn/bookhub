package com.bookhub.dao;

import java.util.List;

import com.bookhub.model.Book;
import com.bookhub.model.Cart;
import com.bookhub.model.CartItem;
import com.bookhub.util.DBUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class CartItemDAO {
	public CartItemDAO() {
		
	}
	
	public static void updateCartItem(int cartItemId, int quantity) {
		EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            String query = "SELECT ci FROM CartItem ci " +
            				"WHERE cartItemId = :cartItemId";
            List<CartItem> cartItems = em.createQuery(query, CartItem.class)
            					.setParameter("cartItemId", cartItemId)
            					.getResultList();
            
            if (!cartItems.isEmpty()) {
            	CartItem cartItem = cartItems.get(0);
            	if (quantity == 0) {
            		em.remove(cartItem);
            	}
            	else {
            		cartItem.setQuantity(quantity);
            	}
            }
            else {
            	throw new IllegalArgumentException("Cart item is not existed");
            }
            
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
	}
	
	public static void addOrIncreaseCartItem(Cart cart, Book book, int quantity) {
		EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            String query = "SELECT ci FROM Cart c JOIN c.cartItems ci " +
                    "WHERE c.cartId = :cartId AND ci.book = :book";
			List<CartItem> cartItems = em.createQuery(query, CartItem.class)
				.setParameter("cartId", cart.getCartId())
				.setParameter("book", book)
				.getResultList();
            
            if (!cartItems.isEmpty()) {
            	CartItem cartItem = cartItems.get(0);
            	cartItem.setQuantity(cartItem.getQuantity() + quantity);
            }
            else {
            	CartItem newCartItem = new CartItem(book, quantity);
            	em.persist(newCartItem);
            }
            
            trans.commit();
        } catch (Exception e) {
            System.out.println(e);
            trans.rollback();
            throw e;
        } finally {
            em.close();
        }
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
