package com.bookhub.controller.admin;

import com.bookhub.model.Book;
import com.bookhub.service.BookService;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/stock")
public class AdminStockServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
        throws ServletException, IOException {

        String action = request.getParameter("action");

        if(action == null) {
            action = "list";
        }

        switch (action) {
            case "list":
                showList(request, response, BookService.getAllBooks());
                break;
            case "available":
                showList(request, response, BookService.getAvailableBooks());
                break;
            case "outOfStock":
                showList(request, response, BookService.getOutOfStockBooks());
                break;
            case "edit":
                int bookId;

                try {
                    bookId = readBookId(request);
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                Book book = BookService.getBookById(bookId);

                if(book == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                showForm(request, response, book);
                break;
            default:
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        if(!"update".equals(action)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int bookId;

        try {
            bookId = readBookId(request);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Book book = BookService.getBookById(bookId);

        if(book == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String error = null;

        try {
            int quantity = readQuantity(request);

            BookService.updateStock(bookId, quantity);
        } catch (NumberFormatException e) {
            error = "Invalid quantity";
        } catch (IllegalArgumentException e) {
            error = e.getMessage() != null ? e.getMessage() : "Invalid stock adjustment";
        } catch (PersistenceException e) {
            log("Stock update failed", e);
            error = "Unable to update stock. Please try again";
        }

        if (error != null) {
            request.setAttribute("error", error);
            showForm(request, response, book);
            return;
        }

        request.getSession().setAttribute(
                "stockSuccess",
                "Cập nhật tồn kho thành công."
        );

        response.sendRedirect(request.getContextPath() + "/admin/stock");
    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response,
                          List<Book> books)
        throws ServletException, IOException {

        request.setAttribute("books", books);

        request.getRequestDispatcher("/WEB-INF/views/admin/stock.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          Book book)
        throws ServletException, IOException {
        request.setAttribute("book", book);
        request.getRequestDispatcher("/WEB-INF/views/admin/stock-form.jsp").forward(request, response);
    }

    private int readBookId(HttpServletRequest request) {
        int bookId = Integer.parseInt(request.getParameter("bookId"));
        if(bookId <= 0) {
            throw new IllegalArgumentException("Invalid Book ID");
        }
        return bookId;
    }

    private int readQuantity(HttpServletRequest request) {

        return Integer.parseInt(request.getParameter("quantity"));
    }
}
