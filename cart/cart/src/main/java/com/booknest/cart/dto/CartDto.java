package com.booknest.cart.dto;


import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

public class CartDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddItemRequest {
        @NotNull private Long bookId;
        @NotBlank private String bookTitle;
        @NotNull @Positive private Double price;
        @NotNull @Positive private Integer quantity;
        private String coverImageUrl;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartItemResponse {
        private Long itemId;
        private Long bookId;
        private String bookTitle;
        private Double price;
        private Integer quantity;
        private String coverImageUrl;
        private Double subtotal;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CartResponse {
        private Long cartId;
        private Long userId;
        private List<CartItemResponse> items;
        private Double totalPrice;
        private Integer totalItems;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UpdateQuantityRequest {
        @NotNull @Positive private Integer quantity;
    }
}
