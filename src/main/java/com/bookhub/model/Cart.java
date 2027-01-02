package com.bookhub.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "cart")
public class Cart implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private int cartId;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "cart_id", nullable = false, updatable = false)
    private List<CartItem> cartItems = new ArrayList<>();

    public Cart() {
    }

    public Cart(User user) {
        setUser(user);
        this.createdAt = LocalDateTime.now();
    }

    public Cart(User user, LocalDateTime createdAt, List<CartItem> cartItems) {
        setUser(user);
        this.createdAt = (createdAt != null) ? createdAt : LocalDateTime.now();
        setCartItems(cartItems);
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems.clear();
        if (cartItems != null) {
            for (CartItem item : cartItems) {
                this.cartItems.add(item);
            }
        }
    }
    
    public void addOrIncreaseCartItem(CartItem newCartItem) {
    	boolean increaseFlag = false;
    	for(CartItem cartItem : this.cartItems) {
    		if (newCartItem.getBook().getBookId() == cartItem.getBook().getBookId()) {
    			cartItem.setQuantity(cartItem.getQuantity() + newCartItem.getQuantity());
    			increaseFlag = true;
    		}
    	}
    	if (!increaseFlag) {
    		this.cartItems.add(newCartItem);
    	}
    }
    
    public boolean isExistedBook(Book book) {
    	return this.cartItems.contains(book);
    }
    
    public BigDecimal getTotalPrice() {
    	BigDecimal totalPrice = new BigDecimal("0");
    	for(CartItem cartItem : this.cartItems) {
    		totalPrice = totalPrice.add(cartItem.getTotalPrice());
    	}
    	return totalPrice;
    }
    
}