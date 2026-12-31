package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.CartDAO;
import com.bookhub.dao.CartItemDAO;
import com.bookhub.model.Book;
import com.bookhub.model.Cart;
import com.bookhub.model.CartItem;
import com.bookhub.model.User;

public class CartService {
	public CartService() {
		
	}
	
	public static void updateCartItem(int cartItemId, int quantity) {
		if (cartItemId <= 0) {
			throw new IllegalArgumentException("Cart item id is invalid");
		}
		if (quantity < 0) {
			throw new IllegalArgumentException("Quantity must be greater or equal than 0");
		}
		CartItemDAO.updateCartItem(cartItemId, quantity);
	}
	
	public static void addOrIncreaseCartItem(Cart cart, int bookId, int quantity) {
		if (cart == null) {
			 throw new IllegalArgumentException("Cart cannot be null");
		}
		if (quantity < 0) {
			throw new IllegalArgumentException("Quantity must be greater or equal than 0");
		}
		Book book = BookDAO.selectById(bookId);
		if (book == null) {
			throw new IllegalArgumentException("Book cannot be null");
		}
		CartItemDAO.addOrIncreaseCartItem(cart, book, quantity);
	}
	
	public static Cart getOrCreateCart(User user) {
		if (user == null) {
			throw new IllegalArgumentException("User cannot be null");
		}
		Cart cart = CartDAO.getOrCreateCart(user);
		return cart;
		
	}
}
