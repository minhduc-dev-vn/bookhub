package com.bookhub.controller.customer;

import com.bookhub.dao.CartDAO;
import com.bookhub.filter.AuthenticationFilter;
import com.bookhub.model.Cart;
import com.bookhub.model.Coupon;
import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import com.bookhub.service.CartService;
import com.bookhub.service.CouponService;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Servlet implementation class CartServlet
 */
@WebServlet("/CartServlet")
public class CartServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CartServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
		String couponParam = request.getParameter("appliedCouponId");
		int couponId = 0;
		try {
			couponId = Integer.parseInt(couponParam);
		} catch (Exception e) {
			
		}
		
		User currentUser = (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY);
		checkCurrentUser(request, response, currentUser);
		Cart cart = CartService.getOrCreateCart(currentUser);
		List<Coupon> coupons = CouponService.getApplicableCoupon(cart);
		if (couponId != 0) {
			for(Coupon coupon : coupons) {
				if(coupon.getCouponId() == couponId) {
					Coupon appliedCoupon = CouponService.getCouponByCouponId(couponId);
					request.setAttribute("appliedCoupon", appliedCoupon);
				}
			}
		}
		request.setAttribute("cart", cart);
		request.setAttribute("coupons", coupons);
		redirectTo(request, response, "/WEB-INF/views/customer/cart.jsp");
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
		String action = request.getParameter("action");
		User currentUser = (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY);
		checkCurrentUser(request, response, currentUser);
		try {
			if (action.equals("add")) {
				int quantity = Integer.parseInt(request.getParameter("quantity"));
				int bookId = Integer.parseInt(request.getParameter("bookId"));
				Cart cart = CartService.getOrCreateCart(currentUser);
				CartService.addOrIncreaseCartItem(cart, bookId, quantity);
				doGet(request, response);
			}
			if (action.equals("update")) {
				int quantity = Integer.parseInt(request.getParameter("quantity"));
				int cartItemId = Integer.parseInt(request.getParameter("cartItemId"));
				CartService.updateCartItem(cartItemId, quantity);
				doGet(request, response);
			}
			if (action.equals("remove")) {
				int cartItemId = Integer.parseInt(request.getParameter("cartItemId"));
				CartService.updateCartItem(cartItemId, 0);
				doGet(request, response);
			}
		}
		catch (IllegalArgumentException e) {
	        e.printStackTrace();
	        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
	    }
	}
	
	private void redirectTo(HttpServletRequest request,HttpServletResponse response, String url) 
			throws ServletException, IOException {
		request.getRequestDispatcher(url).forward(request, response);
	}
	
	private void checkCurrentUser(HttpServletRequest request,HttpServletResponse response, User currentUser) 
			throws ServletException, IOException {
		if (currentUser == null || currentUser.getRole() == UserRole.ADMIN) {
			redirectTo(request, response, "/WEB-INF/views/auth/login.jsp");
		}
	}

}
