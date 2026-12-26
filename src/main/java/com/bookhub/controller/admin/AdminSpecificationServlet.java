package com.bookhub.controller.admin;

import com.bookhub.model.Book;
import com.bookhub.model.Specification;
import com.bookhub.service.BookService;
import com.bookhub.service.SpecificationService;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/specifications")
public class AdminSpecificationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
        throws ServletException, IOException {

        String action = request.getParameter("action");

        if(action == null) {
            action = "list";
        }

        int bookId;
        try {
            bookId = readId(request, "bookId");
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Book book = BookService.getBookById(bookId);

        if(book == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        switch (action) {
            case "list":
                showList(request, response, book);
                break;
            case "new":
                Specification newSpecification = new Specification();
                newSpecification.setBook(book);
                showForm(request, response, book, newSpecification, "insert");
                break;
            case "edit":
                int specificationId;

                try {
                    specificationId = readId(request, "specificationId");
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                Specification specification = SpecificationService.getSpecificationById(specificationId);

                if (specification == null || specification.getBook().getBookId() != bookId) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                showForm(request, response, book, specification, "update");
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
        int specificationId = 0;

        try {
            bookId = readId(request, "bookId");
            if("update".equals(action) || "delete".equals(action)) {
                specificationId = readId(request, "specificationId");
            }
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Book book = BookService.getBookById(bookId);

        if (book == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Specification existingSpecification = null;

        if ("update".equals(action) || "delete".equals(action)) {
            existingSpecification = SpecificationService.getSpecificationById(specificationId);

            if (existingSpecification == null || existingSpecification.getBook().getBookId() != bookId) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Specification specification = null;
        String error = null;

        try {
            switch (action) {

                case "insert":
                    specification = new Specification(
                            book,
                            request.getParameter("name"),
                            request.getParameter("value")
                    );

                    SpecificationService.addSpecification(specification);
                    break;

                case "update":
                    specification = existingSpecification;

                    specification.setName(request.getParameter("name"));

                    specification.setValue(request.getParameter("value"));

                    SpecificationService.updateSpecification(specification);
                    break;

                case "delete":
                    SpecificationService.deleteSpecification(specificationId);
                    break;

                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
            }

        } catch (IllegalArgumentException e) {
            error = e.getMessage() != null
                    ? e.getMessage()
                    : "Invalid specification";
        } catch (PersistenceException e) {
            log("Specification operation failed", e);
            error = "Unable to save changes. Please try again.";
        }

        if (error != null) {
            request.setAttribute("error", error);

            if (specification != null) {
                showForm(request, response, book, specification, action);
            } else {
                showList(request, response, book);
            }
            return;
        }

        String successMessage = null;

        switch (action) {
            case "insert":
                successMessage = "Đã thêm thông số thành công.";
                break;
            case "update":
                successMessage = "Đã cập nhật thông số thành công.";
                break;
            case "delete":
                successMessage = "Đã xóa thông số thành công.";
                break;
        }

        request.getSession().setAttribute("specificationSuccess", successMessage);

        response.sendRedirect(request.getContextPath() + "/admin/specifications?bookId=" + bookId);
    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response,
                          Book book)
        throws ServletException, IOException {
        int bookId = book.getBookId();

        List<Specification> specifications = SpecificationService.getSpecificationsByBook(bookId);

        request.setAttribute("specifications", specifications);
        request.setAttribute("book", book);
        request.setAttribute("bookId", bookId);

        request.getRequestDispatcher("/WEB-INF/views/admin/specifications.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          Book book,
                          Specification specification,
                          String formAction)
        throws ServletException, IOException {

        request.setAttribute("book", book);
        request.setAttribute("bookId", book.getBookId());
        request.setAttribute("specification", specification);
        request.setAttribute("formAction", formAction);

        request.getRequestDispatcher("/WEB-INF/views/admin/specification-form.jsp").forward(request, response);
    }


    private int readId(HttpServletRequest request, String param) {
        int id = Integer.parseInt(request.getParameter(param));

        if(id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        return id;
    }
}
