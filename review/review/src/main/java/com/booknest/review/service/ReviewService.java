package com.booknest.review.service;

import com.booknest.review.dto.ReviewDto;
import java.util.List;

public interface ReviewService {
    ReviewDto.ReviewResponse addReview(ReviewDto.ReviewRequest request);
    List<ReviewDto.ReviewResponse> getByBook(Long bookId);
    List<ReviewDto.ReviewResponse> getByUser(Long userId);
    ReviewDto.ReviewResponse getReviewById(Long reviewId);
    ReviewDto.ReviewResponse updateReview(Long reviewId, ReviewDto.UpdateReviewRequest request);
    void deleteReview(Long reviewId);
    ReviewDto.RatingSummary getRatingSummary(Long bookId);
    List<ReviewDto.ReviewResponse> getAllReviews();
}
