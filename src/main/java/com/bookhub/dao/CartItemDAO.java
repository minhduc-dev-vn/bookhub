package com.bookhub.dao;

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

            CartItem cartItem = em.find(CartItem.class, cartItemId);
            if (cartItem == null) {
                throw new IllegalArgumentException("Cart item does not exist");
            }

            if (quantity == 0) {
                em.remove(cartItem);
            } else {
                cartItem.setQuantity(quantity);
            }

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

   

}