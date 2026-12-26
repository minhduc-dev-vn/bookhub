package com.bookhub.controller.admin;

import com.bookhub.model.Author;
import com.bookhub.service.AuthorService;
import com.bookhub.service.BookService;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/admin/authors")
public class AdminAuthorServlet extends HttpServlet {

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
                showForm(request, response, new Author(), "insert");
                break;
            case "edit":
                int authorId;
                try {
                    authorId = readAuthorId(request);
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                Author author = AuthorService.getAuthorById(authorId);

                if(author == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                showForm(request, response, author, "update");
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

        int authorId = 0;

        if("update".equals(action) || "delete".equals(action)) {
            try {
                authorId = readAuthorId(request);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        Author author = null;
        String error = null;

        try {
            switch (action) {
                case "insert":
                    author = new Author(request.getParameter("name"),
                                        request.getParameter("biography"));
                    AuthorService.addAuthor(author);
                    break;
                case "update":
                    author = new Author(request.getParameter("name"),
                            request.getParameter("biography"));

                    author.setAuthorId(authorId);

                    AuthorService.updateAuthor(author);
                    break;
                case "delete":
                    AuthorService.deleteAuthor(authorId);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
            }
        } catch (PersistenceException e) {
            log("Author operation failed", e);
            error = "Unable to save changes. Please try again";
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        }

        if(error != null) {
            request.setAttribute("error", error);

            if(author != null) {
                showForm(request, response, author, action);
            } else {
                showList(request, response);
            }
            return;
        }

        String successMessage = null;

        switch (action) {
            case "insert":
                successMessage = "Đã thêm tác giả thành công.";
                break;
            case "update":
                successMessage = "Đã lưu thay đổi.";
                break;
            case "delete":
                successMessage = "Đã xóa tác giả thành công.";
                break;
        }

        request.getSession().setAttribute("successMessage", successMessage);

        response.sendRedirect(request.getContextPath() + "/admin/authors");

    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException {
        List<Author> authors = AuthorService.getAllAuthor();

        Map<Integer, Long> bookCounts = new HashMap<>();

        for (Author author : authors) {
            int authorId = author.getAuthorId();
            long count = BookService.countBooksByAuthor(authorId);
            bookCounts.put(authorId, count);
        }

        request.setAttribute("authors", authors);
        request.setAttribute("bookCounts", bookCounts);

        request.getRequestDispatcher("/WEB-INF/views/admin/authors.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          Author author,
                          String formAction)
        throws ServletException, IOException {

        request.setAttribute("author", author);
        request.setAttribute("formAction", formAction);

        request.getRequestDispatcher("/WEB-INF/views/admin/author-form.jsp").forward(request, response);
    }

    private int readAuthorId(HttpServletRequest request) {
        int authorId = Integer.parseInt(request.getParameter("authorId"));

        if(authorId <= 0 ) {
            throw new IllegalArgumentException("Invalid author ID");
        }

        return authorId;
    }
}
