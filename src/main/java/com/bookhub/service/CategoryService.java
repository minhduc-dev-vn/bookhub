package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.CategoryDAO;
import com.bookhub.model.Category;

import java.util.List;

public class CategoryService {

    public static void addCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is null");
        }

        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty"
            );
        }

        CategoryDAO.insert(category);
    }

    public static void updateCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is null");
        }

        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Category name cannot be empty"
            );
        }

        Category existingCategory =
                CategoryDAO.selectById(category.getCategoryId());

        if (existingCategory == null) {
            throw new IllegalArgumentException("Category not found");
        }

        CategoryDAO.update(category);
    }

    public static void deleteCategory(int categoryId) {
        Category category = CategoryDAO.selectById(categoryId);

        if (category == null) {
            throw new IllegalArgumentException("Category not found");
        }

        long count = BookDAO.countBooksByCategory(categoryId);

        if (count > 0) {
            throw new IllegalArgumentException(
                    "Category contains books"
            );
        }

        CategoryDAO.delete(category);
    }

    public static Category getCategoryById(int categoryId) {
        return CategoryDAO.selectById(categoryId);
    }

    public static List<Category> getAllCategories() {
        return CategoryDAO.selectAllCategories();
    }
}
