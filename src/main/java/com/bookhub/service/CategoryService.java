package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.CategoryDAO;
import com.bookhub.model.Category;

public class CategoryService {

    //Trước khi thêm thể loại, kiểm tra đối tượng và tên thể loại có hợp lệ k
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

    //Kiểm tra thể loại có tồn tại hay k khi update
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

    //Kiểm tra thể loại có tồn tại hay k, nếu có thì kiểm tra có sách thuộc thể loại k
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
}
