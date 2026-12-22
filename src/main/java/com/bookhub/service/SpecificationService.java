package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.SpecificationDAO;
import com.bookhub.model.Specification;

import java.util.List;

public class SpecificationService {
    public static void addSpecification(Specification specification) {
        if (specification == null) {
            throw new IllegalArgumentException("Specification is null");
        }

        if (specification.getName() == null ||
                specification.getName().isBlank()) {
            throw new IllegalArgumentException("Invalid specification name");
        }

        if (specification.getBook() == null) {
            throw new IllegalArgumentException("Book is required");
        }

        int bookId = specification.getBook().getBookId();

        if (BookDAO.selectById(bookId) == null) {
            throw new IllegalArgumentException("Book not found");
        }

        SpecificationDAO.insert(specification);
    }

    public static void updateSpecification(Specification specification) {
        if (specification == null) {
            throw new IllegalArgumentException("Specification is null");
        }

        if (specification.getName() == null ||
                specification.getName().isBlank()) {
            throw new IllegalArgumentException("Invalid specification name");
        }

        if (specification.getBook() == null) {
            throw new IllegalArgumentException("Book is required");
        }

        int bookId = specification.getBook().getBookId();

        if (BookDAO.selectById(bookId) == null) {
            throw new IllegalArgumentException("Book not found");
        }

        int specificationId = specification.getSpecificationId();

        if (SpecificationDAO.selectSpecificationById(specificationId) == null) {
            throw new IllegalArgumentException("Specification not found");
        }

        SpecificationDAO.update(specification);
    }

    public static void deleteSpecification(int specificationId) {
        Specification specification =
                SpecificationDAO.selectSpecificationById(specificationId);

        if (specification == null) {
            throw new IllegalArgumentException("Specification not found");
        }

        SpecificationDAO.delete(specification);
    }

    public static List<Specification> getSpecificationsByBook(int bookId) {
        return SpecificationDAO.selectSpecificationsByBook(bookId);
    }

    public static Specification getSpecificationById(int specificationId) {
        return SpecificationDAO.selectSpecificationById(specificationId);
    }
}
