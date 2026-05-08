package com.booknest.review.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

public class ReviewDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReviewRequest {
        @NotNull private Long bookId;
        @NotNull private Long userId;
        @NotBlank private String userName;
        @NotNull @Min(1) @Max(5) private Integer rating;
        private String comment;
        @Builder.Default private boolean verified = false;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReviewResponse {
        private Long reviewId;
        private Long bookId;
        private Long userId;
        private String userName;
        private Integer rating;
        private String comment;
        private LocalDate reviewDate;
        private boolean verified;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UpdateReviewRequest {
        @Min(1) @Max(5) private Integer rating;
        private String comment;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RatingSummary {
        private Long bookId;
        private Double averageRating;
        private Long totalReviews;
    }
}
