package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.CartDAO;
import com.bookhub.model.Book;
import com.bookhub.model.Cart;
import com.bookhub.model.CartItem;
import com.bookhub.model.User;

public class CartService {
	public CartService() {
		
	}
	
	public static void addCartItem(User user, int bookId, int quantity) {
		if (user == null) {
			 throw new IllegalArgumentException("User cannot be null");
		}
		if (quantity <= 0) {
			throw new IllegalArgumentException("Quantity must be greater than 0");
		}
		Book book = BookDAO.selectById(bookId);
		if (book == null) {
			throw new IllegalArgumentException("Book cannot be null");
		}
		Cart cart = new Cart(user);
		CartItem cartItem = new CartItem(cart, book, quantity);
		cart.addCartItem(cartItem);
		CartDAO.insert(cart);
	}
	
	public static Cart getCartByUser(User user) {
		if (user == null) {
			throw new IllegalArgumentException("User cannot be null");
		}
		return CartDAO.selectByUser(user);
	}
}
