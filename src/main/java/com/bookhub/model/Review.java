package com.bookhub.model;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(
        name = "review",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_review_user_book",
                columnNames = {"user_id", "book_id"}
        )
)
public class Review implements Serializable {

    // ATTRIBUTES

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private int reviewId;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private float score;

    @Column(name = "like_count", nullable = false)
    private int likeCount = 0;

    // CONSTRUCTORS

    public Review() {
    }

    public Review(User user, Book book, String content, float score) {
        this.user = user;
        this.book = book;
        this.content = content;
        this.score = score;
        this.likeCount = 0;
    }

    // GETTERS & SETTERS

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int reviewId) {
        this.reviewId = reviewId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public float getScore() {
        return score;
    }

    public void setScore(float score) {
        this.score = score;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = Math.max(0, likeCount);
    }

    // HELPER METHODS FOR VIEW

    public int getRoundedStars() {
        return Math.max(1, Math.min(5, Math.round(score)));
    }
}
