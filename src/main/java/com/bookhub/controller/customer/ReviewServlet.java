package com.bookhub.controller.customer;

import com.bookhub.filter.AuthenticationFilter;
import com.bookhub.model.User;
import com.bookhub.model.enums.UserRole;
import com.bookhub.service.ReviewService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "ReviewServlet", urlPatterns = {"/review", "/review/*"})
public class ReviewServlet extends HttpServlet {

    public static final String SESSION_LIKED_REVIEWS_KEY = "likedReviewMap";
    public static final String FLASH_SUCCESS_KEY = "reviewSuccessMessage";
    public static final String FLASH_ERROR_KEY = "reviewErrorMessage";
    public static final String FLASH_DRAFT_SCORE_KEY = "reviewDraftScore";
    public static final String FLASH_DRAFT_CONTENT_KEY = "reviewDraftContent";
    public static final String FLASH_DRAFT_BOOK_KEY = "reviewDraftBookId";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int bookId = parsePositiveIntOrDefault(request.getParameter("bookId"), -1);
        if (bookId > 0) {
            response.sendRedirect(buildBookDetailRedirectUrl(request, bookId));
        } else {
            response.sendRedirect(request.getContextPath() + "/books");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User currentUser = (session != null)
                ? (User) session.getAttribute(AuthenticationFilter.SESSION_USER_KEY)
                : null;
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (currentUser.getRole() != UserRole.CUSTOMER) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int bookId = parsePositiveIntOrDefault(request.getParameter("bookId"), -1);
        String action = request.getParameter("action");
        ReviewService reviewService = new ReviewService();

        if ("like".equalsIgnoreCase(action)) {
            handleLikeAction(request, response, session, currentUser, reviewService, bookId);
            return;
        }

        handleSubmitAction(request, response, session, currentUser, reviewService, bookId);
    }

    private void handleSubmitAction(HttpServletRequest request,
                                    HttpServletResponse response,
                                    HttpSession session,
                                    User currentUser,
                                    ReviewService reviewService,
                                    int bookId) throws IOException {
        String rawScore = request.getParameter("score");
        String content = request.getParameter("content");

        try {
            if (bookId <= 0) {
                throw new IllegalArgumentException("Không xác định được cuốn sách cần đánh giá.");
            }
            float score = parseScore(rawScore);
            boolean updated = reviewService.saveCustomerReview(currentUser, bookId, score, content);

            synchronized (session.getId().intern()) {
                clearDraftAttributes(session);
                session.setAttribute(
                        FLASH_SUCCESS_KEY,
                        updated
                                ? "Đã cập nhật đánh giá và chấm điểm của bạn cho cuốn sách này."
                                : "Cảm ơn bạn đã gửi đánh giá cho cuốn sách này!"
                );
            }
            response.sendRedirect(buildBookDetailRedirectUrl(request, bookId));
        } catch (IllegalArgumentException e) {
            synchronized (session.getId().intern()) {
                session.setAttribute(FLASH_ERROR_KEY, e.getMessage());
                if (bookId > 0) {
                    session.setAttribute(FLASH_DRAFT_BOOK_KEY, bookId);
                    session.setAttribute(FLASH_DRAFT_SCORE_KEY, parseDraftStarOrDefault(rawScore, 5));
                    session.setAttribute(FLASH_DRAFT_CONTENT_KEY, content);
                }
            }
            if (bookId > 0) {
                response.sendRedirect(buildBookDetailRedirectUrl(request, bookId));
            } else {
                response.sendRedirect(request.getContextPath() + "/books");
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void handleLikeAction(HttpServletRequest request,
                                  HttpServletResponse response,
                                  HttpSession session,
                                  User currentUser,
                                  ReviewService reviewService,
                                  int bookId) throws IOException {
        int reviewId = parsePositiveIntOrDefault(request.getParameter("reviewId"), -1);

        try {
            synchronized (session.getId().intern()) {
                Object existingObj = session.getAttribute(SESSION_LIKED_REVIEWS_KEY);
                Map<String, Boolean> likedMap;
                if (existingObj instanceof Map<?, ?>) {
                    likedMap = (Map<String, Boolean>) existingObj;
                } else {
                    likedMap = new HashMap<>();
                    session.setAttribute(SESSION_LIKED_REVIEWS_KEY, likedMap);
                }

                String reviewKey = "rv_" + reviewId;
                boolean currentlyLiked = Boolean.TRUE.equals(likedMap.get(reviewKey));
                reviewService.toggleLikeReview(currentUser, reviewId, bookId, currentlyLiked);

                if (currentlyLiked) {
                    likedMap.remove(reviewKey);
                } else {
                    likedMap.put(reviewKey, Boolean.TRUE);
                }
            }
        } catch (IllegalArgumentException e) {
            synchronized (session.getId().intern()) {
                session.setAttribute(FLASH_ERROR_KEY, e.getMessage());
            }
        }

        if (bookId > 0) {
            response.sendRedirect(buildBookDetailRedirectUrl(request, bookId));
        } else {
            response.sendRedirect(request.getContextPath() + "/books");
        }
    }

    private float parseScore(String rawScore) {
        if (rawScore == null || rawScore.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn số sao đánh giá (từ 1 đến 5 sao).");
        }
        try {
            return Float.parseFloat(rawScore.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Điểm đánh giá không hợp lệ.");
        }
    }

    private int parseDraftStarOrDefault(String rawScore, int fallback) {
        if (rawScore == null || rawScore.trim().isEmpty()) {
            return fallback;
        }
        try {
            int rounded = Math.round(Float.parseFloat(rawScore.trim()));
            return Math.max(1, Math.min(5, rounded));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private int parsePositiveIntOrDefault(String raw, int fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String buildBookDetailRedirectUrl(HttpServletRequest request, int bookId) {
        return request.getContextPath() + "/books?action=detail&bookId=" + bookId + "#reviews";
    }

    private void clearDraftAttributes(HttpSession session) {
        session.removeAttribute(FLASH_DRAFT_BOOK_KEY);
        session.removeAttribute(FLASH_DRAFT_SCORE_KEY);
        session.removeAttribute(FLASH_DRAFT_CONTENT_KEY);
    }
}
