package com.booknest.wishlist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

public class WishlistDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddBookRequest {
        @NotNull  private Long bookId;
        @NotBlank private String bookTitle;
        private String author;
        private Double bookPrice;
        private String coverImageUrl;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WishlistItemResponse {
        private Long itemId;
        private Long bookId;
        private String bookTitle;
        private String author;
        private Double bookPrice;
        private String coverImageUrl;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WishlistResponse {
        private Long wishlistId;
        private Long userId;
        private LocalDate createdAt;
        private List<WishlistItemResponse> items;
        private Integer totalItems;
    }
}
