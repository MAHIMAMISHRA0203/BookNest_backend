package com.booknest.cart.controller;

import com.booknest.cart.dto.CartDto;
import com.booknest.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart Service", description = "Shopping cart management APIs")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;
 
    @GetMapping("/{userId}")
    @Operation(summary = "Get cart for a user")
    public ResponseEntity<CartDto.CartResponse> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartByUser(userId));
    }

    @PostMapping("/{userId}/items")
    @Operation(summary = "Add item to cart")
    public ResponseEntity<CartDto.CartResponse> addItem(
            @PathVariable Long userId,
            @Valid @RequestBody CartDto.AddItemRequest request) {
        return ResponseEntity.ok(cartService.addItem(userId, request));
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<CartDto.CartResponse> removeItem(
            @PathVariable Long userId, @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItem(userId, itemId));
    }

    @PatchMapping("/{userId}/items/{itemId}")
    @Operation(summary = "Update item quantity")
    public ResponseEntity<CartDto.CartResponse> updateQuantity(
            @PathVariable Long userId, @PathVariable Long itemId,
            @Valid @RequestBody CartDto.UpdateQuantityRequest request) {
        return ResponseEntity.ok(cartService.updateQuantity(userId, itemId, request.getQuantity()));
    }

    @DeleteMapping("/{userId}/clear")
    @Operation(summary = "Clear all items from cart")
    public ResponseEntity<Map<String, String>> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(Map.of("message", "Cart cleared successfully"));
    }

    @GetMapping("/{userId}/total")
    @Operation(summary = "Get cart total price")
    public ResponseEntity<Map<String, Double>> cartTotal(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("total", cartService.cartTotal(userId)));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Admin: Get all carts")
    public ResponseEntity<List<CartDto.CartResponse>> getAllCarts() {
        return ResponseEntity.ok(cartService.getAllCarts());
    }
}