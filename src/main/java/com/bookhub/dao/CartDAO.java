package com.bookhub.dao;

import java.util.List;

import com.bookhub.model.Book;
import com.bookhub.model.Cart;
import com.bookhub.model.CartItem;
import com.bookhub.model.User;
import com.bookhub.util.DBUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class CartDAO {
	public CartDAO() {
		
	}
	
	 public static void addOrIncreaseCartItem(Cart cart, Book book, int quantity) {
	        EntityManager em = DBUtil.getEmFactory().createEntityManager();
	        EntityTransaction trans = em.getTransaction();
	        try {
	            trans.begin();
	            Cart managedCart = em.find(Cart.class, cart.getCartId());
	            Book managedBook = em.find(Book.class, book.getBookId());

	            if (managedCart == null) {
	                throw new IllegalArgumentException("Cart does not exist");
	            }
	            if (managedBook == null) {
	                throw new IllegalArgumentException("Book does not exist");
	            }
	            
	            
	            CartItem cartItem = new CartItem(managedBook, quantity);
	            managedCart.addOrIncreaseCartItem(cartItem);

	            trans.commit();
	        } catch (Exception e) {
	            if (trans.isActive()) {
	                trans.rollback();
	            }
	            throw e;
	        } finally {
	            em.close();
	        }
	    }
	
	public static Cart getOrCreateCart(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            String query = "select c from Cart c " +
            				"left join fetch c.user u " +
                            "left join fetch c.cartItems ci " +
                            "left join fetch ci.book " +
                            "where u = :user";
            List<Cart> carts = em.createQuery(query, Cart.class)
	            		.setParameter("user", user)
	            		.getResultList();
            
            if (!carts.isEmpty()) {
            	return carts.get(0);
            }
            
            trans.begin();
            Cart newCart = new Cart(user);
            em.persist(newCart);
            trans.commit();
            return newCart;
            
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
