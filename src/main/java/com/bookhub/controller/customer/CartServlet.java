package com.bookhub.controller.customer;

import com.bookhub.filter.AuthenticationFilter;
import com.bookhub.model.Cart;
import com.bookhub.model.User;
import com.bookhub.service.CartService;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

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
		doPost(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		HttpSession session = request.getSession();
		String action = request.getParameter("action");
		int quantity = Integer.parseInt(request.getParameter("quantity"));
		User currentUser = (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY);
		
		try {
			if (action.equals("add")) {
//				int bookId = Integer.parseInt(request.getParameter("bookId"));
//				CartService.addCartItem(currentUser, bookId, quantity);
//				Cart cart = CartService.getCartByUser(currentUser);
//				request.setAttribute("cart", cart);
//				redirectTo(request, response, "/WEB-INF/views/customer/cart.jsp");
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

}
