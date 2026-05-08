package com.booknest.cart.service;

import com.booknest.cart.dto.CartDto;
import com.booknest.cart.entity.Cart;
import com.booknest.cart.entity.CartItem;
import com.booknest.cart.exception.BookNestException;
import com.booknest.cart.repository.CartRepository;
import com.booknest.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;

    @Override
    public CartDto.CartResponse getCartByUser(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createNewCart(userId));
        return mapToResponse(cart);
    }

    @Override
    @Transactional
    public CartDto.CartResponse addItem(Long userId, CartDto.AddItemRequest request) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createNewCart(userId));

        // Check if book already in cart → increase quantity
        cart.getItems().stream()
                .filter(i -> i.getBookId().equals(request.getBookId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + request.getQuantity()),
                        () -> {
                            CartItem item = CartItem.builder()
                                    .bookId(request.getBookId())
                                    .bookTitle(request.getBookTitle())
                                    .price(request.getPrice())
                                    .quantity(request.getQuantity())
                                    .coverImageUrl(request.getCoverImageUrl())
                                    .cart(cart)
                                    .build();
                            cart.getItems().add(item);
                        }
                );
        recalcTotal(cart);
        return mapToResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartDto.CartResponse removeItem(Long userId, Long itemId) {
        Cart cart = findCartOrThrow(userId);
        cart.getItems().removeIf(i -> i.getItemId().equals(itemId));
        recalcTotal(cart);
        return mapToResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartDto.CartResponse updateQuantity(Long userId, Long itemId, Integer quantity) {
        Cart cart = findCartOrThrow(userId);
        cart.getItems().stream()
                .filter(i -> i.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new BookNestException("Item not found in cart"))
                .setQuantity(quantity);
        recalcTotal(cart);
        return mapToResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId).orElse(null);
        if (cart != null) {
            cart.getItems().clear();
            cart.setTotalPrice(0.0);
            cartRepository.save(cart);
        }
    }

    @Override
    public Double cartTotal(Long userId) {
        return cartRepository.findByUserId(userId)
                .map(Cart::getTotalPrice).orElse(0.0);
    }

    @Override
    public List<CartDto.CartResponse> getAllCarts() {
        return cartRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Cart createNewCart(Long userId) {
        Cart cart = Cart.builder().userId(userId).totalPrice(0.0).build();
        return cartRepository.save(cart);
    }

    private Cart findCartOrThrow(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BookNestException("Cart not found for user: " + userId));
    }

    private void recalcTotal(Cart cart) {
        double total = cart.getItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
        cart.setTotalPrice(total);
    }

    private CartDto.CartResponse mapToResponse(Cart cart) {
        List<CartDto.CartItemResponse> items = cart.getItems().stream()
                .map(i -> CartDto.CartItemResponse.builder()
                        .itemId(i.getItemId())
                        .bookId(i.getBookId())
                        .bookTitle(i.getBookTitle())
                        .price(i.getPrice())
                        .quantity(i.getQuantity())
                        .coverImageUrl(i.getCoverImageUrl())
                        .subtotal(i.getPrice() * i.getQuantity())
                        .build())
                .collect(Collectors.toList());

        return CartDto.CartResponse.builder()
                .cartId(cart.getCartId())
                .userId(cart.getUserId())
                .items(items)
                .totalPrice(cart.getTotalPrice())
                .totalItems(items.size())
                .build();
    }
}