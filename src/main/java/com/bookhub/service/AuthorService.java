package com.bookhub.service;

import com.bookhub.dao.AuthorDAO;
import com.bookhub.dao.BookDAO;
import com.bookhub.model.Author;

import java.util.List;

public class AuthorService {
    public static void addAuthor(Author author) {
        if(author == null) {
            throw new IllegalArgumentException("Author is null");
        }

        if(author.getName() == null || author.getName().isBlank()) {
            throw new IllegalArgumentException("Author name cannot be empty");
        }

        AuthorDAO.insert(author);
    }

    public static void updateAuthor(Author author) {
        if(author == null) {
            throw new IllegalArgumentException("Author is null");
        }

        if(author.getName() == null || author.getName().isBlank()) {
            throw new IllegalArgumentException("Author name cannot be empty");
        }

        Author existingAuthor = AuthorDAO.selectById(author.getAuthorId());

        if(existingAuthor == null) {
            throw new IllegalArgumentException("Author not found");
        }

        AuthorDAO.update(author);
    }

    public static void deleteAuthor(int authorId) {
        Author author = AuthorDAO.selectById(authorId);

        if(author == null) {
            throw new IllegalArgumentException("Author not found");
        }

        long count = BookDAO.countBooksByAuthor(authorId);

        if(count > 0) {
            throw new IllegalArgumentException("Author writes books");
        }

        AuthorDAO.delete(author);
    }

    public static Author getAuthorById(int authorId) {
        return AuthorDAO.selectById(authorId);
    }

    public static List<Author> getAllAuthor() {
        return AuthorDAO.selectAllAuthors();
    }
}
