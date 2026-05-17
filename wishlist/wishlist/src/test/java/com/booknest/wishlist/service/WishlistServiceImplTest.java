package com.booknest.wishlist.service;

import com.booknest.wishlist.dto.WishlistDto;
import com.booknest.wishlist.entity.Wishlist;
import com.booknest.wishlist.entity.WishlistItem;
import com.booknest.wishlist.exception.BookNestException;
import com.booknest.wishlist.repository.WishlistRepository;
import com.booknest.wishlist.service.impl.WishlistServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WishlistServiceImplTest {

    @Mock
    private WishlistRepository wishlistRepository;

    @InjectMocks
    private WishlistServiceImpl wishlistService;

    @Test
    void getWishlistCreatesWhenMissing() {
        when(wishlistRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(i -> i.getArgument(0));

        WishlistDto.WishlistResponse response = wishlistService.getWishlistByUser(1L);
        assertEquals(1L, response.getUserId());
        assertEquals(0, response.getTotalItems());
    }

    @Test
    void addBookAddsItemWhenNotPresent() {
        Wishlist wishlist = Wishlist.builder().userId(2L).build();
        when(wishlistRepository.findByUserId(2L)).thenReturn(Optional.of(wishlist));
        when(wishlistRepository.save(wishlist)).thenReturn(wishlist);

        WishlistDto.AddBookRequest req = WishlistDto.AddBookRequest.builder()
                .bookId(7L).bookTitle("T1").author("A").bookPrice(100.0).build();

        WishlistDto.WishlistResponse response = wishlistService.addBook(2L, req);
        assertEquals(1, response.getItems().size());
    }

    @Test
    void addBookThrowsWhenDuplicate() {
        WishlistItem item = WishlistItem.builder().itemId(1L).bookId(7L).bookTitle("T1").build();
        Wishlist wishlist = Wishlist.builder().userId(3L).items(new java.util.ArrayList<>(List.of(item))).build();
        when(wishlistRepository.findByUserId(3L)).thenReturn(Optional.of(wishlist));

        WishlistDto.AddBookRequest req = WishlistDto.AddBookRequest.builder().bookId(7L).bookTitle("T1").build();
        BookNestException ex = assertThrows(BookNestException.class, () -> wishlistService.addBook(3L, req));
        assertEquals("Book already exists in wishlist", ex.getMessage());
    }

    @Test
    void removeBookThrowsWhenMissing() {
        Wishlist wishlist = Wishlist.builder().userId(4L).build();
        when(wishlistRepository.findByUserId(4L)).thenReturn(Optional.of(wishlist));

        BookNestException ex = assertThrows(BookNestException.class, () -> wishlistService.removeBook(4L, 99L));
        assertTrue(ex.getMessage().contains("Item not found in wishlist"));
    }
}
