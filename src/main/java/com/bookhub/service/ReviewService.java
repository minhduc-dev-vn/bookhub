package com.bookhub.service;

import com.bookhub.dao.BookDAO;
import com.bookhub.dao.ReviewDAO;
import com.bookhub.dao.UserDAO;
import com.bookhub.model.Book;
import com.bookhub.model.Review;
import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;

import java.io.Serializable;
import java.util.List;

public class ReviewService {

    private static final int MIN_CONTENT_LENGTH = 3;
    private static final int MAX_CONTENT_LENGTH = 2000;

    public static class BookReviewSummary implements Serializable {
        private final List<Review> reviews;
        private final long totalCount;
        private final double averageScore;
        private final int roundedAverageStars;
        private final Review currentUserReview;

        public BookReviewSummary(List<Review> reviews,
                                 long totalCount,
                                 double averageScore,
                                 Review currentUserReview) {
            this.reviews = reviews;
            this.totalCount = totalCount;
            this.averageScore = averageScore;
            this.roundedAverageStars = totalCount > 0
                    ? Math.max(1, Math.min(5, (int) Math.round(averageScore)))
                    : 0;
            this.currentUserReview = currentUserReview;
        }

        public List<Review> getReviews() {
            return reviews;
        }

        public long getTotalCount() {
            return totalCount;
        }

        public double getAverageScore() {
            return averageScore;
        }

        public int getRoundedAverageStars() {
            return roundedAverageStars;
        }

        public Review getCurrentUserReview() {
            return currentUserReview;
        }
    }

    public BookReviewSummary loadBookReviewSummary(int bookId, User currentUser) {
        List<Review> reviews = ReviewDAO.selectByBook(bookId);
        long totalCount = reviews.size();
        double averageScore = 0.0;
        if (totalCount > 0) {
            double sum = 0.0;
            for (Review r : reviews) {
                sum += r.getScore();
            }
            averageScore = sum / totalCount;
        }

        Review currentUserReview = null;
        if (currentUser != null && currentUser.getRole() == UserRole.CUSTOMER) {
            for (Review r : reviews) {
                if (r.getUser() != null && r.getUser().getUserId() == currentUser.getUserId()) {
                    currentUserReview = r;
                    break;
                }
            }
        }

        return new BookReviewSummary(reviews, totalCount, averageScore, currentUserReview);
    }

    /**
     * QD29: Lưu mới hoặc cập nhật đánh giá sách của khách hàng đã đăng nhập.
     *
     * @return true nếu là cập nhật đánh giá cũ, false nếu tạo đánh giá mới.
     */
    public boolean saveCustomerReview(User currentUser, int bookId, float score, String rawContent) {
        requireCustomer(currentUser, "Chỉ tài khoản Khách hàng đã đăng nhập mới được gửi đánh giá sách.");

        if (bookId <= 0) {
            throw new IllegalArgumentException("Mã sách không hợp lệ.");
        }
        Book book = BookDAO.selectById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Không tìm thấy sách cần đánh giá.");
        }

        User managedUser = UserDAO.selectById(currentUser.getUserId());
        if (managedUser == null || managedUser.getRole() != UserRole.CUSTOMER) {
            throw new IllegalArgumentException("Tài khoản khách hàng không hợp lệ.");
        }

        if (!Float.isFinite(score) || score < 1.0f || score > 5.0f) {
            throw new IllegalArgumentException("Điểm đánh giá phải nằm trong khoảng từ 1 đến 5 sao.");
        }
        float normalizedScore = Math.round(score * 10.0f) / 10.0f;

        if (rawContent == null || rawContent.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập nội dung nhận xét cho cuốn sách.");
        }
        String cleanContent = rawContent.trim();
        if (cleanContent.length() < MIN_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Nội dung nhận xét phải có ít nhất " + MIN_CONTENT_LENGTH + " ký tự.");
        }
        if (cleanContent.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Nội dung nhận xét không được vượt quá " + MAX_CONTENT_LENGTH + " ký tự.");
        }

        Review existing = ReviewDAO.selectByUserAndBook(managedUser.getUserId(), bookId);
        if (existing != null) {
            existing.setScore(normalizedScore);
            existing.setContent(cleanContent);
            ReviewDAO.update(existing);
            return true;
        }

        Review newReview = new Review(managedUser, book, cleanContent, normalizedScore);
        ReviewDAO.insert(newReview);
        return false;
    }

    /**
     * QD30: Khách hàng đã đăng nhập thích (hoặc bỏ thích trong cùng phiên) một đánh giá sách.
     */
    public Review toggleLikeReview(User currentUser, int reviewId, int expectedBookId, boolean currentlyLiked) {
        requireCustomer(currentUser, "Chỉ tài khoản Khách hàng đã đăng nhập mới được thích đánh giá.");

        if (reviewId <= 0) {
            throw new IllegalArgumentException("Mã đánh giá không hợp lệ.");
        }
        Review existing = ReviewDAO.selectById(reviewId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy đánh giá này.");
        }
        if (expectedBookId > 0 && existing.getBook().getBookId() != expectedBookId) {
            throw new IllegalArgumentException("Đánh giá không thuộc cuốn sách hiện tại.");
        }

        int delta = currentlyLiked ? -1 : 1;
        Review updated = ReviewDAO.adjustLikeCount(reviewId, delta);
        if (updated == null) {
            throw new IllegalArgumentException("Không tìm thấy đánh giá để cập nhật lượt thích.");
        }
        return updated;
    }

    private void requireCustomer(User user, String message) {
        if (user == null || user.getRole() != UserRole.CUSTOMER) {
            throw new IllegalArgumentException(message);
        }
    }
}
