package com.booknest.cart.service;

import com.booknest.cart.dto.CartDto;
import com.booknest.cart.entity.Cart;
import com.booknest.cart.entity.CartItem;
import com.booknest.cart.exception.BookNestException;
import com.booknest.cart.repository.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    @Test
    void getCartByUserCreatesCartWhenMissing() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(i -> i.getArgument(0));

        CartDto.CartResponse response = cartService.getCartByUser(1L);

        assertEquals(1L, response.getUserId());
        assertEquals(0.0, response.getTotalPrice());
        assertEquals(0, response.getTotalItems());
    }

    @Test
    void addItemAddsNewItemAndRecalculatesTotal() {
        Cart cart = Cart.builder().userId(2L).build();
        when(cartRepository.findByUserId(2L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto.AddItemRequest req = CartDto.AddItemRequest.builder()
                .bookId(100L).bookTitle("Book A").price(250.0).quantity(2).build();

        CartDto.CartResponse response = cartService.addItem(2L, req);

        assertEquals(1, response.getItems().size());
        assertEquals(500.0, response.getTotalPrice());
    }

    @Test
    void addItemIncreasesQuantityWhenBookAlreadyExists() {
        CartItem existing = CartItem.builder().itemId(10L).bookId(101L).bookTitle("Book B").price(100.0).quantity(1).build();
        Cart cart = Cart.builder().userId(2L).items(new java.util.ArrayList<>(List.of(existing))).build();
        when(cartRepository.findByUserId(2L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto.AddItemRequest req = CartDto.AddItemRequest.builder()
                .bookId(101L).bookTitle("Book B").price(100.0).quantity(3).build();

        CartDto.CartResponse response = cartService.addItem(2L, req);

        assertEquals(1, response.getItems().size());
        assertEquals(4, cart.getItems().get(0).getQuantity());
        assertEquals(400.0, response.getTotalPrice());
    }

    @Test
    void updateQuantityThrowsWhenItemMissing() {
        Cart cart = Cart.builder().userId(3L).build();
        when(cartRepository.findByUserId(3L)).thenReturn(Optional.of(cart));

        BookNestException ex = assertThrows(BookNestException.class,
                () -> cartService.updateQuantity(3L, 999L, 5));
        assertEquals("Item not found in cart", ex.getMessage());
    }

    @Test
    void deleteAndClearPathsWork() {
        CartItem item = CartItem.builder().itemId(5L).bookId(1L).price(100.0).quantity(2).build();
        Cart cart = Cart.builder().userId(4L).items(new java.util.ArrayList<>(List.of(item))).totalPrice(200.0).build();
        when(cartRepository.findByUserId(4L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(cart);

        CartDto.CartResponse afterRemove = cartService.removeItem(4L, 5L);
        assertEquals(0, afterRemove.getItems().size());
        assertEquals(0.0, afterRemove.getTotalPrice());

        cart.getItems().add(item);
        cart.setTotalPrice(200.0);
        cartService.clearCart(4L);
        assertEquals(0, cart.getItems().size());
        assertEquals(0.0, cart.getTotalPrice());
    }
}
