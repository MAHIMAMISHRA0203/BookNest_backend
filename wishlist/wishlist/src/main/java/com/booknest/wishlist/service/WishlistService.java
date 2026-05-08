package com.booknest.wishlist.service;

import com.booknest.wishlist.dto.WishlistDto;
import java.util.List;

public interface WishlistService {
    WishlistDto.WishlistResponse getWishlistByUser(Long userId);
    WishlistDto.WishlistResponse addBook(Long userId, WishlistDto.AddBookRequest request);
    WishlistDto.WishlistResponse removeBook(Long userId, Long itemId);
    void clearWishlist(Long userId);
    List<WishlistDto.WishlistResponse> getAllWishlists();
}
