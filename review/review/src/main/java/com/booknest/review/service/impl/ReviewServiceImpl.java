package com.booknest.review.service.impl;

import com.booknest.review.dto.ReviewDto;
import com.booknest.review.entity.Review;
import com.booknest.review.exception.BookNestException;
import com.booknest.review.repository.ReviewRepository;
import com.booknest.review.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    @Override
    @Transactional
    public ReviewDto.ReviewResponse addReview(ReviewDto.ReviewRequest request) {
        reviewRepository.findByBookIdAndUserId(request.getBookId(), request.getUserId())
                .ifPresent(r -> { throw new BookNestException(
                        "You have already reviewed this book"); });

        Review review = Review.builder()
                .bookId(request.getBookId())
                .userId(request.getUserId())
                .userName(request.getUserName())
                .rating(request.getRating())
                .comment(request.getComment())
                .verified(request.isVerified())
                .build();

        return mapToResponse(reviewRepository.save(review));
    }

    @Override
    public List<ReviewDto.ReviewResponse> getByBook(Long bookId) {
        return reviewRepository.findByBookId(bookId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<ReviewDto.ReviewResponse> getByUser(Long userId) {
        return reviewRepository.findByUserId(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public ReviewDto.ReviewResponse getReviewById(Long reviewId) {
        return mapToResponse(findOrThrow(reviewId));
    }

    @Override
    @Transactional
    public ReviewDto.ReviewResponse updateReview(Long reviewId,
            ReviewDto.UpdateReviewRequest request) {
        Review review = findOrThrow(reviewId);
        if (request.getRating() != null) review.setRating(request.getRating());
        if (request.getComment() != null) review.setComment(request.getComment());
        return mapToResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new BookNestException("Review not found: " + reviewId);
        }
        reviewRepository.deleteById(reviewId);
    }

    @Override
    public ReviewDto.RatingSummary getRatingSummary(Long bookId) {
        Double avg = reviewRepository.avgRatingByBookId(bookId);
        Long count = reviewRepository.countByBookId(bookId);
        return ReviewDto.RatingSummary.builder()
                .bookId(bookId)
                .averageRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0)
                .totalReviews(count != null ? count : 0L)
                .build();
    }

    @Override
    public List<ReviewDto.ReviewResponse> getAllReviews() {
        return reviewRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Review findOrThrow(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BookNestException("Review not found: " + reviewId));
    }

    private ReviewDto.ReviewResponse mapToResponse(Review r) {
        return ReviewDto.ReviewResponse.builder()
                .reviewId(r.getReviewId())
                .bookId(r.getBookId())
                .userId(r.getUserId())
                .userName(r.getUserName())
                .rating(r.getRating())
                .comment(r.getComment())
                .reviewDate(r.getReviewDate())
                .verified(r.isVerified())
                .build();
    }
}
