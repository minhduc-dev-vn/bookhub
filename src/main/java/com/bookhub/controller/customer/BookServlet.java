package com.bookhub.controller.customer;

import com.bookhub.model.Book;
import com.bookhub.model.Category;
import com.bookhub.model.Publisher;
import com.bookhub.model.Specification;
import com.bookhub.service.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/books")
public class BookServlet extends HttpServlet {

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
            case "search":
                String title = request.getParameter("title");

                showList(request, response, BookService.searchBooksByTitle(title));
            case "category":
                int categoryId = readId(request, "categoryId");

                Category category = CategoryService.getCategoryById(categoryId);

                if(category == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                showList(request, response, BookService.getBooksByCategory(category));
                break;
            case "author":
                int authorId = readId(request, "authorId");

                showList(request, response, BookService.getBooksByAuthor(authorId));
                break;
            case "publisher":
                int publisherId= readId(request, "publisherId");

                Publisher publisher = PublisherService.getPublisherById(publisherId);

                if(publisher == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                showList(request, response, BookService.getBooksByPublisher(publisher));
                break;
            case "price":
                BigDecimal max = readPrice(request, "max");
                BigDecimal min = readPrice(request, "min");

                showList(request, response, BookService.getBooksByPrice(min, max));
                break;
                
        }


    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response,
                          List<Book> books)
        throws ServletException, IOException {
        request.setAttribute("books", books);
        request.setAttribute("categories", CategoryService.getAllCategories());
        request.setAttribute("authors", AuthorService.getAllAuthor());
        request.setAttribute("publishers", PublisherService.getAllPublishers());

        request.getRequestDispatcher("/WEB-INF/views/customer/book/list.jsp").forward(request, response);
    }

    private void showDetail(HttpServletRequest request,
                            HttpServletResponse response,
                            Book book)
        throws ServletException, IOException {

        List<Specification> specifications = SpecificationService.getSpecificationsByBook(book.getBookId());
        request.setAttribute("book", book);
        request.setAttribute("specifications", specifications);

        request.getRequestDispatcher("/WEB-INF/views/customer/book/detail.jsp");
    }

    private void showDetail(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

    }

    private int readId(HttpServletRequest request, String param) {
        int id = Integer.parseInt(request.getParameter(param));

        if(id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        return id;
    }

    private BigDecimal readPrice(HttpServletRequest request, String param) {
        String value = request.getParameter(param);

        if(value == null || value.isBlank()) {
            throw new IllegalArgumentException("Price is required");
        }

        return new BigDecimal(value);
    }
}
