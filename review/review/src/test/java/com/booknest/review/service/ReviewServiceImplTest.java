package com.booknest.review.service;

import com.booknest.review.dto.ReviewDto;
import com.booknest.review.entity.Review;
import com.booknest.review.exception.BookNestException;
import com.booknest.review.repository.ReviewRepository;
import com.booknest.review.service.impl.ReviewServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    void addReviewThrowsWhenAlreadyReviewed() {
        Review existing = Review.builder().reviewId(1L).bookId(1L).userId(1L).build();
        when(reviewRepository.findByBookIdAndUserId(1L, 1L)).thenReturn(Optional.of(existing));

        ReviewDto.ReviewRequest req = ReviewDto.ReviewRequest.builder()
                .bookId(1L).userId(1L).userName("U").rating(5).comment("x").build();
        BookNestException ex = assertThrows(BookNestException.class, () -> reviewService.addReview(req));
        assertTrue(ex.getMessage().contains("already reviewed"));
    }

    @Test
    void addAndUpdateReviewWorks() {
        ReviewDto.ReviewRequest req = ReviewDto.ReviewRequest.builder()
                .bookId(2L).userId(3L).userName("U").rating(4).comment("good").build();
        when(reviewRepository.findByBookIdAndUserId(2L, 3L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenAnswer(i -> i.getArgument(0));

        ReviewDto.ReviewResponse added = reviewService.addReview(req);
        assertEquals(4, added.getRating());

        Review review = Review.builder().reviewId(8L).bookId(2L).userId(3L).rating(3).comment("old").build();
        when(reviewRepository.findById(8L)).thenReturn(Optional.of(review));
        when(reviewRepository.save(review)).thenReturn(review);

        ReviewDto.UpdateReviewRequest update = new ReviewDto.UpdateReviewRequest(5, "great");
        ReviewDto.ReviewResponse updated = reviewService.updateReview(8L, update);
        assertEquals(5, updated.getRating());
        assertEquals("great", updated.getComment());
    }

    @Test
    void getRatingSummaryDefaultsWhenNulls() {
        when(reviewRepository.avgRatingByBookId(10L)).thenReturn(null);
        when(reviewRepository.countByBookId(10L)).thenReturn(null);

        ReviewDto.RatingSummary summary = reviewService.getRatingSummary(10L);
        assertEquals(0.0, summary.getAverageRating());
        assertEquals(0L, summary.getTotalReviews());
    }

    @Test
    void deleteReviewThrowsWhenMissing() {
        when(reviewRepository.existsById(99L)).thenReturn(false);
        assertThrows(BookNestException.class, () -> reviewService.deleteReview(99L));
    }

    @Test
    void getByBookMapsResults() {
        Review review = Review.builder().reviewId(2L).bookId(11L).userId(4L).userName("A").rating(5).build();
        when(reviewRepository.findByBookId(11L)).thenReturn(List.of(review));
        assertEquals(1, reviewService.getByBook(11L).size());
    }
}
