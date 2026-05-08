package com.booknest.order.controller;

import com.booknest.order.dto.OrderDto;
import com.booknest.order.service.OrderService;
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
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Order Service", description = "Order placement, tracking, and management APIs")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/payment-intent")
    @Operation(summary = "Create Stripe payment intent before placing order")
    public ResponseEntity<OrderDto.PaymentIntentResponse> createPaymentIntent(
            @Valid @RequestBody OrderDto.PaymentIntentRequest request) {
        return new ResponseEntity<>(orderService.createStripePaymentIntent(request), HttpStatus.CREATED);
    }

    @PostMapping("/place")
    @Operation(summary = "Place a new order (COD, Wallet, or Stripe after successful payment)")
    public ResponseEntity<OrderDto.OrderResponse> placeOrder(@Valid @RequestBody OrderDto.PlaceOrderRequest request) {
        return new ResponseEntity<>(orderService.placeOrder(request), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Admin: Get all orders")
    public ResponseEntity<List<OrderDto.OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<OrderDto.OrderResponse> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get orders by user")
    public ResponseEntity<List<OrderDto.OrderResponse>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @PatchMapping("/{orderId}/status")
    @Operation(summary = "Admin: Update order status")
    public ResponseEntity<OrderDto.OrderResponse> changeStatus(
            @PathVariable Long orderId,
            @RequestBody OrderDto.StatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.changeStatus(orderId, request.getStatus()));
    }

    @PatchMapping("/{orderId}/cancel")
    @Operation(summary = "Customer: Cancel an order")
    public ResponseEntity<OrderDto.OrderResponse> cancelOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "Admin: Delete an order")
    public ResponseEntity<Map<String, String>> deleteOrder(@PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.ok(Map.of("message", "Order deleted"));
    }

    @GetMapping("/addresses/user/{userId}")
    @Operation(summary = "Get saved addresses for a user")
    public ResponseEntity<List<OrderDto.AddressResponse>> getAddresses(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getAddressesByUser(userId));
    }

    @PostMapping("/addresses/{userId}")
    @Operation(summary = "Save a new address")
    public ResponseEntity<OrderDto.AddressResponse> saveAddress(
            @PathVariable Long userId,
            @Valid @RequestBody OrderDto.AddressRequest request) {
        return new ResponseEntity<>(orderService.saveAddress(userId, request), HttpStatus.CREATED);
    }

    @DeleteMapping("/addresses/{addressId}")
    @Operation(summary = "Delete a saved address")
    public ResponseEntity<Map<String, String>> deleteAddress(@PathVariable Long addressId) {
        orderService.deleteAddress(addressId);
        return ResponseEntity.ok(Map.of("message", "Address deleted"));
    }

    @GetMapping("/admin/analytics")
    @Operation(summary = "Admin: Get platform order analytics")
    public ResponseEntity<OrderDto.AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(orderService.getAnalytics());
    }
}
