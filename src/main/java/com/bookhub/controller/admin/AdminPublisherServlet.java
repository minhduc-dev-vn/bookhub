package com.bookhub.controller.admin;

import com.bookhub.model.Publisher;
import com.bookhub.service.PublisherService;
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

@WebServlet("/admin/publishers")
public class AdminPublisherServlet extends HttpServlet {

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
                showForm(request, response, new Publisher(), "insert");
                break;
            case "edit":
                int publisherId;
                try {
                    publisherId = readPublisherId(request);
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                Publisher publisher = PublisherService.getPublisherById(publisherId);

                if(publisher == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                showForm(request, response, publisher, "update");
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

        int publisherId = 0;

        if("update".equals(action) || "delete".equals(action)) {
            try {
                publisherId = readPublisherId(request);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        Publisher publisher = null;
        String error = null;

        try {
            switch (action) {
                case "insert":
                    publisher = new Publisher(request.getParameter("name"),
                                                request.getParameter("phone"),
                                                request.getParameter("email"),
                                                request.getParameter("address"));
                    PublisherService.addPublisher(publisher);
                    break;
                case "update":
                    publisher = new Publisher(request.getParameter("name"),
                            request.getParameter("phone"),
                            request.getParameter("email"),
                            request.getParameter("address"));

                    publisher.setPublisherId(publisherId);

                    PublisherService.updatePublisher(publisher);
                    break;
                case "delete":
                    PublisherService.deletePublisher(publisherId);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
            }
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        } catch (PersistenceException e) {
            log("Publisher operation faild", e);
            error = "Unable to save changes. Please try again";
        }

        if(error != null) {
            request.setAttribute("error", error);
            if(publisher != null) {
                showForm(request, response, publisher, action);
            } else {
                showList(request, response);
            }
            return;
        }

        String successMessage = null;
        switch (action) {
            case "insert":
                successMessage = "Đã thêm nhà xuất bản thành công.";
                break;
            case "update":
                successMessage = "Đã lưu thay đổi.";
                break;
            case "delete":
                successMessage = "Đã xóa nhà xuất bản thành công.";
                break;
        }

        request.getSession().setAttribute("successMessage", successMessage);

        response.sendRedirect(request.getContextPath() + "/admin/publishers");
    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException {
        List<Publisher> publishers = PublisherService.getAllPublishers();

        Map<Integer, Long> bookCounts = new HashMap<>();

        for (Publisher publisher : publishers) {
            int publisherId = publisher.getPublisherId();
            long count = BookService.countBooksByPublisher(publisherId);
            bookCounts.put(publisherId, count);
        }

        request.setAttribute("publishers", publishers);
        request.setAttribute("bookCounts", bookCounts);

        request.getRequestDispatcher("/WEB-INF/views/admin/publishers.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request,
                          HttpServletResponse response,
                          Publisher publisher,
                          String formAction)
        throws ServletException, IOException {
            request.setAttribute("publisher", publisher);
            request.setAttribute("formAction", formAction);

            request.getRequestDispatcher("/WEB-INF/views/admin/publisher-form.jsp").forward(request, response);
    }

    private int readPublisherId(HttpServletRequest request) {
        int publisherId = Integer.parseInt(request.getParameter("publisherId"));

        if(publisherId <= 0) {
            throw new IllegalArgumentException("Invalid Publisher ID");
        }

        return publisherId;
    }
}
