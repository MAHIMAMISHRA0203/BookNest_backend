package com.booknest.review.controller;

import com.booknest.review.dto.ReviewDto;
import com.booknest.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Review Service", description = "Book reviews, ratings and moderation APIs")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Add a review for a book",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewDto.ReviewResponse> addReview(
            @Valid @RequestBody ReviewDto.ReviewRequest request) {
        return new ResponseEntity<>(reviewService.addReview(request), HttpStatus.CREATED);
    }

    @GetMapping("/book/{bookId}")
    @Operation(summary = "Get all reviews for a book")
    public ResponseEntity<List<ReviewDto.ReviewResponse>> getByBook(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getByBook(bookId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all reviews by a user",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ReviewDto.ReviewResponse>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getByUser(userId));
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "Get a review by ID")
    public ResponseEntity<ReviewDto.ReviewResponse> getById(@PathVariable Long reviewId) {
        return ResponseEntity.ok(reviewService.getReviewById(reviewId));
    }

    @PutMapping("/{reviewId}")
    @Operation(summary = "Update a review",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewDto.ReviewResponse> updateReview(
            @PathVariable Long reviewId,
            @RequestBody ReviewDto.UpdateReviewRequest request) {
        return ResponseEntity.ok(reviewService.updateReview(reviewId, request));
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a review",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
    }

    @GetMapping("/book/{bookId}/summary")
    @Operation(summary = "Get average rating and total reviews for a book")
    public ResponseEntity<ReviewDto.RatingSummary> getRatingSummary(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getRatingSummary(bookId));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Admin: Get all reviews",
               security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ReviewDto.ReviewResponse>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }
}
