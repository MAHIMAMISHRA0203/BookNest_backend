package com.booknest.book_service.dto;


import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

public class BookDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class BookRequest {
        @NotBlank(message = "Title is required")
        private String title;

        @NotBlank(message = "Author is required")
        private String author;

        private String isbn;

        @NotBlank(message = "Genre is required")
        private String genre;

        private String publisher;

        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        private Double price;

        @NotNull(message = "Stock is required")
        @PositiveOrZero(message = "Stock must be 0 or more")
        private Integer stock;

        private String description;
        private String coverImageUrl;
        private LocalDate publishedDate;
        private boolean featured;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class BookResponse {
        private Long bookId;
        private String title;
        private String author;
        private String isbn;
        private String genre;
        private String publisher;
        private Double price;
        private Integer stock;
        private Double rating;
        private String description;
        private String coverImageUrl;
        private LocalDate publishedDate;
        private boolean featured;
        private boolean active;
        private boolean inStock;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class StockUpdateRequest {
        @NotNull
        @PositiveOrZero
        private Integer stock;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class RatingUpdateRequest {
        @NotNull
        @DecimalMin("0.0") @DecimalMax("5.0")
        private Double rating;
    }
}
