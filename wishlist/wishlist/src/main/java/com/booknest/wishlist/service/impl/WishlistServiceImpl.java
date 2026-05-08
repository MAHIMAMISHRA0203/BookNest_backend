package com.booknest.wishlist.service.impl;

import com.booknest.wishlist.dto.WishlistDto;
import com.booknest.wishlist.entity.Wishlist;
import com.booknest.wishlist.entity.WishlistItem;
import com.booknest.wishlist.exception.BookNestException;
import com.booknest.wishlist.repository.WishlistRepository;
import com.booknest.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;

    @Override
    public WishlistDto.WishlistResponse getWishlistByUser(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseGet(() -> createNewWishlist(userId));
        return mapToResponse(wishlist);
    }

    @Override
    @Transactional
    public WishlistDto.WishlistResponse addBook(Long userId, WishlistDto.AddBookRequest request) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseGet(() -> createNewWishlist(userId));

        // Check if book already in wishlist
        boolean alreadyExists = wishlist.getItems().stream()
                .anyMatch(i -> i.getBookId().equals(request.getBookId()));
        if (alreadyExists) {
            throw new BookNestException("Book already exists in wishlist");
        }

        WishlistItem item = WishlistItem.builder()
                .bookId(request.getBookId())
                .bookTitle(request.getBookTitle())
                .author(request.getAuthor())
                .bookPrice(request.getBookPrice())
                .coverImageUrl(request.getCoverImageUrl())
                .wishlist(wishlist)
                .build();

        wishlist.getItems().add(item);
        return mapToResponse(wishlistRepository.save(wishlist));
    }

    @Override
    @Transactional
    public WishlistDto.WishlistResponse removeBook(Long userId, Long itemId) {
        Wishlist wishlist = findWishlistOrThrow(userId);
        boolean removed = wishlist.getItems().removeIf(i -> i.getItemId().equals(itemId));
        if (!removed) {
            throw new BookNestException("Item not found in wishlist: " + itemId);
        }
        return mapToResponse(wishlistRepository.save(wishlist));
    }

    @Override
    @Transactional
    public void clearWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId).orElse(null);
        if (wishlist != null) {
            wishlist.getItems().clear();
            wishlistRepository.save(wishlist);
        }
    }

    @Override
    public List<WishlistDto.WishlistResponse> getAllWishlists() {
        return wishlistRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Wishlist createNewWishlist(Long userId) {
        Wishlist wishlist = Wishlist.builder().userId(userId).build();
        return wishlistRepository.save(wishlist);
    }

    private Wishlist findWishlistOrThrow(Long userId) {
        return wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new BookNestException(
                        "Wishlist not found for user: " + userId));
    }

    private WishlistDto.WishlistResponse mapToResponse(Wishlist wishlist) {
        List<WishlistDto.WishlistItemResponse> items = wishlist.getItems().stream()
                .map(i -> WishlistDto.WishlistItemResponse.builder()
                        .itemId(i.getItemId())
                        .bookId(i.getBookId())
                        .bookTitle(i.getBookTitle())
                        .author(i.getAuthor())
                        .bookPrice(i.getBookPrice())
                        .coverImageUrl(i.getCoverImageUrl())
                        .build())
                .collect(Collectors.toList());

        return WishlistDto.WishlistResponse.builder()
                .wishlistId(wishlist.getWishlistId())
                .userId(wishlist.getUserId())
                .createdAt(wishlist.getCreatedAt())
                .items(items)
                .totalItems(items.size())
                .build();
    }
}
