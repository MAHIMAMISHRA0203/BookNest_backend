package com.booknest.order.dto;

import com.booknest.order.entity.Order;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PlaceOrderRequest {
        @NotNull private Long userId;
        @Email private String userEmail;
        @NotEmpty private List<OrderItemRequest> items;
        @NotNull private AddressRequest shippingAddress;
        @NotNull private Order.PaymentMode paymentMode;
        private String paymentReferenceId;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentIntentRequest {
        @NotNull private Long userId;
        @NotEmpty private List<OrderItemRequest> items;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaymentIntentResponse {
        private String paymentIntentId;
        private String clientSecret;
        private Double amount;
        private String currency;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemRequest {
        @NotNull private Long bookId;
        @NotBlank private String bookTitle;
        @NotBlank private String author;
        @NotNull @Positive private Double price;
        @NotNull @Positive private Integer quantity;
        private String coverImageUrl;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddressRequest {
        @NotBlank private String fullName;
        @NotBlank private String mobileNumber;
        @NotBlank private String flatNumber;
        @NotBlank private String city;
        @NotBlank private String state;
        @NotBlank private String pincode;
        private boolean defaultAddress;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderResponse {
        private Long orderId;
        private Long userId;
        private LocalDateTime orderDate;
        private Double amountPaid;
        private String modeOfPayment;
        private String orderStatus;
        private String invoiceNumber;
        private List<OrderItemResponse> items;
        private AddressResponse shippingAddress;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrderItemResponse {
        private Long itemId;
        private Long bookId;
        private String bookTitle;
        private String author;
        private Double price;
        private Integer quantity;
        private Double subtotal;
        private String coverImageUrl;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AddressResponse {
        private Long addressId;
        private String fullName;
        private String mobileNumber;
        private String flatNumber;
        private String city;
        private String state;
        private String pincode;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class StatusUpdateRequest {
        @NotBlank private String status;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AnalyticsResponse {
        private Long totalOrders;
        private Double totalRevenue;
        private Long deliveredOrders;
        private Long cancelledOrders;
        private Long pendingOrders;
    }
}
