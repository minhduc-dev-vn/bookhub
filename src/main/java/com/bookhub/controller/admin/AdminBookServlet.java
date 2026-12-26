package com.bookhub.controller.admin;

import com.bookhub.model.Author;
import com.bookhub.model.Book;
import com.bookhub.model.Category;
import com.bookhub.model.Publisher;
import com.bookhub.service.AuthorService;
import com.bookhub.service.BookService;
import com.bookhub.service.CategoryService;
import com.bookhub.service.PublisherService;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/books")
public class AdminBookServlet extends HttpServlet {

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
                showList(request, response);
                break;
            case "new":
                showForm(request, response, new Book(), "insert");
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

                showForm(request, response, book, "update");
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

        if(action == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int bookId = 0;

        if("update".equals(action) || "delete".equals(action)) {
            try {
                bookId = readBookId(request);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        Book book = null;
        String error = null;

        try {
            switch (action) {
                case "insert":
                    book = new Book();

                    readBookForm(request, book);

                    int stockQuantity = Integer.parseInt(request.getParameter("stockQuantity"));

                    book.setStockQuantity(stockQuantity);

                    BookService.addBook(book);
                    break;
                case "update":
                    book = BookService.getBookById(bookId);

                    if(book == null) {
                        throw new IllegalArgumentException("Book NOT FOUND");
                    }

                    readBookForm(request, book);

                    BookService.updateBook(book);
                    break;
                case "delete":
                    BookService.deleteBook(bookId);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
            }
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        } catch (PersistenceException e) {
            log("Book operation failed", e);
            error = "Unable to save changes. Please try again";
        }

        if(error != null) {
            request.setAttribute("error", error);
            if(book != null) {
                showForm(request, response, book, action);
            } else {
                showList(request, response);
            }
            return;
        }

        String successMessage = null;

        switch (action) {
            case "insert":
                successMessage = "Đã thêm sách thành công.";
                break;
            case "update":
                successMessage = "Đã cập nhật thông tin sách.";
                break;
            case "delete":
                successMessage = "Đã xóa sách thành công.";
                break;
        }

        request.getSession().setAttribute("bookSuccess", successMessage);

        response.sendRedirect(request.getContextPath() + "/admin/books");
    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException {
        List<Book> books = BookService.getAllBooks();

        request.setAttribute("books", books);

        request.getRequestDispatcher("/WEB-INF/views/admin/books.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          Book book,
                          String formAction)
        throws ServletException, IOException {

        List<Category> categories = CategoryService.getAllCategories();
        List<Publisher> publishers = PublisherService.getAllPublishers();
        List<Author> authors = AuthorService.getAllAuthor();

        request.setAttribute("book", book);
        request.setAttribute("formAction", formAction);
        request.setAttribute("categories", categories);
        request.setAttribute("publishers", publishers);
        request.setAttribute("authors", authors);

        request.getRequestDispatcher("/WEB-INF/views/admin/book-form.jsp").forward(request, response);
    }

    private int readBookId(HttpServletRequest request) {
        int bookId = Integer.parseInt(request.getParameter("bookId"));

        if(bookId <= 0) {
            throw new IllegalArgumentException("Invalid Book ID");
        }
        return bookId;
    }

    private void readBookForm(HttpServletRequest request, Book book) {
        book.setIsbn(request.getParameter("isbn"));
        book.setTitle(request.getParameter("title"));
        book.setDescription(request.getParameter("description"));
        book.setCoverImage(request.getParameter("coverImage"));

        String price = request.getParameter("price");

        if (price == null || price.isBlank()) {
            throw new IllegalArgumentException("Price is required");
        }

        book.setPrice(new BigDecimal(price));

        int categoryId = Integer.parseInt(request.getParameter("categoryId"));

        Category category = CategoryService.getCategoryById(categoryId);

        if(category == null) {
            throw new IllegalArgumentException("Category NOT FOUND");
        }

        book.setCategory(category);

        int publisherId = Integer.parseInt(request.getParameter("publisherId"));

        Publisher publisher = PublisherService.getPublisherById(publisherId);

        if(publisher == null) {
            throw new IllegalArgumentException("Publisher NOT FOUND");
        }

        book.setPublisher(publisher);

        String[] authorIds = request.getParameterValues("authorIds");

        List<Author> authors = new ArrayList<>();

        if(authorIds != null) {
            for(String id : authorIds) {
                int authorId = Integer.parseInt(id);

                Author author = AuthorService.getAuthorById(authorId);

                if(author == null) {
                    throw new IllegalArgumentException("Author NOT FOUND");
                }

                authors.add(author);
            }
        }

        book.setAuthors(authors);
    }
}
