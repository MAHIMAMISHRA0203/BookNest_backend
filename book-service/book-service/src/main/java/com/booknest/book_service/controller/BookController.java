package com.booknest.book_service.controller;

import com.booknest.book_service.dto.BookDto;
import com.booknest.book_service.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
@Tag(name = "Book Service", description = "Book catalog, search, and inventory management APIs")
public class BookController {

    private final BookService bookService;



    @GetMapping
    @Operation(summary = "Get all active books")
    public ResponseEntity<List<BookDto.BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }


    @GetMapping("/{bookId}")
    @Operation(summary = "Get book by ID")
    public ResponseEntity<BookDto.BookResponse> getBookById(@PathVariable Long bookId) {
        return ResponseEntity.ok(bookService.getBookById(bookId));
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(summary = "Get book by ISBN")
    public ResponseEntity<BookDto.BookResponse> getBookByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));
    }

    @GetMapping("/search")
    @Operation(summary = "Search books by keyword (title, author, genre, ISBN, publisher)")
    public ResponseEntity<List<BookDto.BookResponse>> searchBooks(
            @Parameter(description = "Search keyword") @RequestParam String keyword) {
        return ResponseEntity.ok(bookService.searchBooks(keyword));
    }

    @GetMapping("/genre/{genre}")
    @Operation(summary = "Get books by genre")
    public ResponseEntity<List<BookDto.BookResponse>> getByGenre(@PathVariable String genre) {
        return ResponseEntity.ok(bookService.getByGenre(genre));
    }

    @GetMapping("/author/{author}")
    @Operation(summary = "Get books by author")
    public ResponseEntity<List<BookDto.BookResponse>> getByAuthor(@PathVariable String author) {
        return ResponseEntity.ok(bookService.getByAuthor(author));
    }

    @GetMapping("/featured")
    @Operation(summary = "Get featured books")
    public ResponseEntity<List<BookDto.BookResponse>> getFeaturedBooks() {
        return ResponseEntity.ok(bookService.getFeaturedBooks());
    }

    @GetMapping("/new-arrivals")
    @Operation(summary = "Get new arrivals (sorted by creation date)")
    public ResponseEntity<List<BookDto.BookResponse>> getNewArrivals() {
        return ResponseEntity.ok(bookService.getNewArrivals());
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated books")
    public ResponseEntity<List<BookDto.BookResponse>> getTopRated() {
        return ResponseEntity.ok(bookService.getTopRated());
    }

    @GetMapping("/price-range")
    @Operation(summary = "Get books within a price range")
    public ResponseEntity<List<BookDto.BookResponse>> getByPriceRange(
            @RequestParam Double min, @RequestParam Double max) {
        return ResponseEntity.ok(bookService.getByPriceRange(min, max));
    }

    // Admin-only endpoints
    @PostMapping
    @Operation(summary = "Admin: Add a new book", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookDto.BookResponse> addBook(@Valid @RequestBody BookDto.BookRequest request) {
        return new ResponseEntity<>(bookService.addBook(request), HttpStatus.CREATED);
    }

    @PutMapping("/{bookId}")
    @Operation(summary = "Admin: Update book details", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookDto.BookResponse> updateBook(
            @PathVariable Long bookId,
            @Valid @RequestBody BookDto.BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(bookId, request));
    }

    @DeleteMapping("/{bookId}")
    @Operation(summary = "Admin: Soft-delete a book", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> deleteBook(@PathVariable Long bookId) {
        bookService.deleteBook(bookId);
        return ResponseEntity.ok(Map.of("message", "Book deleted successfully"));
    }

    @PatchMapping("/{bookId}/stock")
    @Operation(summary = "Admin: Update book stock level", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookDto.BookResponse> updateStock(
            @PathVariable Long bookId,
            @Valid @RequestBody BookDto.StockUpdateRequest request) {
        return ResponseEntity.ok(bookService.updateStock(bookId, request.getStock()));
    }

    @PatchMapping("/{bookId}/rating")
    @Operation(summary = "Internal: Update book average rating (called by review-service)")
    public ResponseEntity<BookDto.BookResponse> updateRating(
            @PathVariable Long bookId,
            @Valid @RequestBody BookDto.RatingUpdateRequest request) {
        return ResponseEntity.ok(bookService.updateRating(bookId, request.getRating()));
    }

    @GetMapping("/admin/low-stock")
    @Operation(summary = "Admin: Get low-stock books", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<BookDto.BookResponse>> getLowStockBooks(
            @RequestParam(defaultValue = "5") Integer threshold) {
        return ResponseEntity.ok(bookService.getLowStockBooks(threshold));
    }

    @GetMapping("/admin/out-of-stock")
    @Operation(summary = "Admin: Get out-of-stock books", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<BookDto.BookResponse>> getOutOfStockBooks() {
        return ResponseEntity.ok(bookService.getOutOfStockBooks());
    }
}