package com.booknest.cart.service;


import com.booknest.cart.dto.CartDto;
import java.util.List;

public interface CartService {
    CartDto.CartResponse getCartByUser(Long userId);
    CartDto.CartResponse addItem(Long userId, CartDto.AddItemRequest request);
    CartDto.CartResponse removeItem(Long userId, Long itemId);
    CartDto.CartResponse updateQuantity(Long userId, Long itemId, Integer quantity);
    void clearCart(Long userId);
    Double cartTotal(Long userId);
    List<CartDto.CartResponse> getAllCarts();
}