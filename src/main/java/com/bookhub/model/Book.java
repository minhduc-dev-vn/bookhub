package com.bookhub.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "book")
public class Book implements Serializable {

    //ATTRIBUTES

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_id")
    private int bookId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "cover_image")
    private String coverImage;

    @ManyToOne(optional = false)
    @JoinColumn(name = "publisher_id", nullable = false)
    private Publisher publisher;

    @OneToMany(mappedBy = "book")
    private List<Specification> specifications = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "book_author",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id")
    )
    private List<Author> authors = new ArrayList<>();

    //CONSTRUCTORS

    public Book() {
    }

    public Book(Category category,
                String isbn,
                String title,
                BigDecimal price,
                int stockQuantity,
                String description,
                String coverImage,
                Publisher publisher,
                List<Specification> specifications,
                List<Author> authors) {

        this.category = category;
        this.isbn = isbn;
        this.title = title;
        setPrice(price);
        setStockQuantity(stockQuantity);
        this.description = description;
        this.coverImage = coverImage;
        this.publisher = publisher;
        this.specifications = specifications;
        setAuthors(authors);
    }

    //GETTERS & SETTERS

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Invalid book price");
        }

        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative"
            );
        }

        this.stockQuantity = stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Publisher getPublisher() {
        return publisher;
    }

    public void setPublisher(Publisher publisher) {
        this.publisher = publisher;
    }

    public List<Specification> getSpecifications() {
        return specifications;
    }

    public void setSpecifications(
            List<Specification> specifications) {
        this.specifications = specifications;
    }

    public List<Author> getAuthors() {
        return authors;
    }

    public void setAuthors(List<Author> authors) {
        if (authors == null || authors.isEmpty()) {
            throw new IllegalArgumentException(
                    "Book must have at least one author"
            );
        }
        this.authors = authors;
    }

    //BUSINESS METHODS

    public boolean isAvailable(int quantity) {
        return quantity > 0 && stockQuantity >= quantity;
    }

    public void adjustStock(int quantity) {
        int newStock = Math.addExact(stockQuantity, quantity);

        if (newStock < 0) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        this.stockQuantity = newStock;
    }


}