package com.bookhub.controller.admin;

import com.bookhub.model.Category;
import com.bookhub.service.CategoryService;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {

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
                showForm(request, response, new Category(), "insert");
                break;
            case "edit":
                int categoryId;
                try {
                    categoryId = readCategoryId(request);
                } catch (IllegalArgumentException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }

                Category category = CategoryService.getCategoryById(categoryId);

                if (category == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                showForm(request, response, category, "update");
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

        int categoryId = 0;

        if("update".equals(action) || "delete".equals(action)) {
            try {
                categoryId = readCategoryId(request);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        Category category = null;
        String error = null;

        try {
            switch (action) {
                case "insert":
                    category = new Category(request.getParameter("name"),
                                            request.getParameter("description"));

                    CategoryService.addCategory(category);
                    break;
                case "update":
                    category = new Category(request.getParameter("name"),
                            request.getParameter("description"));

                    category.setCategoryId(categoryId);

                    CategoryService.updateCategory(category);
                    break;
                case "delete":
                    CategoryService.deleteCategory(categoryId);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
            }
        } catch (IllegalArgumentException e) {
            error = e.getMessage();
        } catch (PersistenceException e) {
            log("Category operation failed", e);
            error = "Unable to save changes. Please try again.";
        }

        if(error != null) {
            request.setAttribute("error", error);

            if(category != null) {
                showForm(request, response, category, action);
            } else {
                showList(request, response);
            }
            return;
        }

        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }

    private void showList(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException {
        List<Category> categories = CategoryService.getAllCategories();

        request.setAttribute("categories", categories);

        request.getRequestDispatcher("/WEB-INF/views/admin/category/list.jsp").forward(request, response);
    }

    public void showForm(HttpServletRequest request,
                         HttpServletResponse response,
                         Category category,
                         String formAction)
        throws ServletException, IOException {

        request.setAttribute("category", category);
        request.setAttribute("formAction", formAction);

        request.getRequestDispatcher("/WEB-INF/views/admin/category/form.jsp").forward(request, response);
    }

    public int readCategoryId(HttpServletRequest request) {
        int categoryId = Integer.parseInt(request.getParameter("categoryId"));

        if(categoryId <= 0) {
            throw new IllegalArgumentException("Invalid category ID");
        }

        return categoryId;
    }
}
