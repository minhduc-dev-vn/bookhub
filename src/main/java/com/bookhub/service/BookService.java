package com.bookhub.service;

import com.bookhub.dao.*;
import com.bookhub.model.*;

import java.math.BigDecimal;
import java.util.List;

public class BookService {

    public static void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book is null");
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Invalid book title");
        }

        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new IllegalArgumentException("Invalid ISBN");
        }

        book.setIsbn(book.getIsbn().strip());

        if (BookDAO.selectByIsbn(book.getIsbn()) != null) {
            throw new IllegalArgumentException("ISBN already exists");
        }

        if (book.getPrice() == null || book.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Invalid book price");
        }

        if (book.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Invalid stock quantity");
        }

        if (book.getCategory() == null) {
            throw new IllegalArgumentException("Category is required");
        }

        if (CategoryDAO.selectById(
                book.getCategory().getCategoryId()) == null) {
            throw new IllegalArgumentException("Category not found");
        }

        if (book.getPublisher() == null) {
            throw new IllegalArgumentException("Publisher is required");
        }

        if (PublisherDAO.selectById(
                book.getPublisher().getPublisherId()) == null) {
            throw new IllegalArgumentException("Publisher not found");
        }

        if (book.getAuthors() == null || book.getAuthors().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book must have at least one author"
            );
        }

        for (Author author : book.getAuthors()) {
            if (author == null ||
                    AuthorDAO.selectById(author.getAuthorId()) == null) {
                throw new IllegalArgumentException("Author not found");
            }
        }

        BookDAO.insert(book);
    }

    public static void updateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book is null");
        }

        if (BookDAO.selectById(book.getBookId()) == null) {
            throw new IllegalArgumentException("Book not found");
        }

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new IllegalArgumentException("Invalid book title");
        }

        if (book.getIsbn() == null || book.getIsbn().isBlank()) {
            throw new IllegalArgumentException("Invalid ISBN");
        }

        book.setIsbn(book.getIsbn().strip());

        Book existingBook = BookDAO.selectByIsbn(book.getIsbn());

        if (existingBook != null &&
                existingBook.getBookId() != book.getBookId()) {
            throw new IllegalArgumentException("ISBN already exists");
        }

        if (book.getPrice() == null || book.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Invalid book price");
        }

        if (book.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Invalid stock quantity");
        }

        if (book.getCategory() == null) {
            throw new IllegalArgumentException("Category is required");
        }

        if (CategoryDAO.selectById(
                book.getCategory().getCategoryId()) == null) {
            throw new IllegalArgumentException("Category not found");
        }

        if (book.getPublisher() == null) {
            throw new IllegalArgumentException("Publisher is required");
        }

        if (PublisherDAO.selectById(
                book.getPublisher().getPublisherId()) == null) {
            throw new IllegalArgumentException("Publisher not found");
        }

        if (book.getAuthors() == null || book.getAuthors().isEmpty()) {
            throw new IllegalArgumentException(
                    "Book must have at least one author"
            );
        }

        for (Author author : book.getAuthors()) {
            if (author == null ||
                    AuthorDAO.selectById(author.getAuthorId()) == null) {
                throw new IllegalArgumentException("Author not found");
            }
        }

        BookDAO.update(book);
    }

    public static void deleteBook(int bookId) {
        Book book = BookDAO.selectById(bookId);

        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }

        List<Specification> specifications =
                SpecificationDAO.selectSpecificationsByBook(bookId);

        if (!specifications.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book still contains specifications"
            );
        }

        BookDAO.delete(book);
    }

    public static Book getBookById(int bookId) {
        return BookDAO.selectById(bookId);
    }

    public static Book getBookByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("Invalid ISBN");
        }

        return BookDAO.selectByIsbn(isbn);
    }

    public static List<Book> getAllBooks() {
        return BookDAO.selectAllBooks();
    }

    public static List<Book> searchBooksByTitle(String title) {
        if (title == null || title.isBlank()) {
            return BookDAO.selectAllBooks();
        }

        return BookDAO.searchBooksByTitle(title);
    }

    public static List<Book> getBooksByCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is null");
        }

        return BookDAO.selectBooksByCategory(category);
    }

    public static List<Book> getBooksByAuthor(int authorId) {
        return BookDAO.selectBooksByAuthor(authorId);
    }

    public static List<Book> getBooksByPublisher(Publisher publisher) {
        if (publisher == null) {
            throw new IllegalArgumentException("Publisher is null");
        }

        return BookDAO.selectBooksByPublisher(publisher);
    }

    public static List<Book> getBooksByPrice(
            BigDecimal min, BigDecimal max) {

        if (min == null || max == null ||
                min.signum() < 0 || min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Invalid price range");
        }

        return BookDAO.selectBooksByPrice(min, max);
    }

    public static List<Book> getAvailableBooks() {
        return BookDAO.selectAvailableBooks();
    }

    public static List<Book> getOutOfStockBooks() {
        return BookDAO.selectOutOfStockBooks();
    }

    public static void updateStock(int bookId, int quantity) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid book ID");
        }

        if (quantity == 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        BookDAO.updateStock(bookId, quantity);
    }

    public static long countBooksByCategory(int categoryId) {
        return BookDAO.countBooksByCategory(categoryId);
    }

    public static long countBooksByAuthor(int authorId) {
        return BookDAO.countBooksByAuthor(authorId);
    }

    public static long countBooksByPublisher(int publisherId) {
        return BookDAO.countBooksByPublisher(publisherId);
    }
}