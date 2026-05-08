package com.booknest.wishlist.controller;

import com.booknest.wishlist.dto.WishlistDto;
import com.booknest.wishlist.service.WishlistService;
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
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist Service", description = "Customer wishlist management APIs")
@SecurityRequirement(name = "bearerAuth")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping("/{userId}")
    @Operation(summary = "Get wishlist for a user")
    public ResponseEntity<WishlistDto.WishlistResponse> getWishlist(
            @PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlistByUser(userId));
    }

    @PostMapping("/{userId}/add")
    @Operation(summary = "Add a book to wishlist")
    public ResponseEntity<WishlistDto.WishlistResponse> addBook(
            @PathVariable Long userId,
            @Valid @RequestBody WishlistDto.AddBookRequest request) {
        return new ResponseEntity<>(
                wishlistService.addBook(userId, request), HttpStatus.CREATED);
    }

    @DeleteMapping("/{userId}/items/{itemId}")
    @Operation(summary = "Remove a book from wishlist")
    public ResponseEntity<WishlistDto.WishlistResponse> removeBook(
            @PathVariable Long userId,
            @PathVariable Long itemId) {
        return ResponseEntity.ok(wishlistService.removeBook(userId, itemId));
    }

    @DeleteMapping("/{userId}/clear")
    @Operation(summary = "Clear entire wishlist")
    public ResponseEntity<Map<String, String>> clearWishlist(@PathVariable Long userId) {
        wishlistService.clearWishlist(userId);
        return ResponseEntity.ok(Map.of("message", "Wishlist cleared successfully"));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "Admin: Get all wishlists")
    public ResponseEntity<List<WishlistDto.WishlistResponse>> getAllWishlists() {
        return ResponseEntity.ok(wishlistService.getAllWishlists());
    }
}
