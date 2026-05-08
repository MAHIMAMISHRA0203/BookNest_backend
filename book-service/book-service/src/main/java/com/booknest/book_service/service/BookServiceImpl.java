package com.booknest.book_service.service;



import com.booknest.book_service.dto.BookDto;
import com.booknest.book_service.entity.Book;
import com.booknest.book_service.exception.BookNestException;
import com.booknest.book_service.repository.BookRepository;
import com.booknest.book_service.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import lombok.*;
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Override
    @Transactional
    @CacheEvict(value = {"allBooks", "booksById"}, allEntries = true)
    public BookDto.BookResponse addBook(BookDto.BookRequest request) {
        if (request.getIsbn() != null && bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new BookNestException("Book with ISBN " + request.getIsbn() + " already exists");
        }
        Book book = Book.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .genre(request.getGenre())
                .publisher(request.getPublisher())
                .price(request.getPrice())
                .stock(request.getStock())
                .description(request.getDescription())
                .coverImageUrl(request.getCoverImageUrl())
                .publishedDate(request.getPublishedDate())
                .featured(request.isFeatured())
                .active(true)
                .rating(0.0)
                .build();
        return mapToResponse(bookRepository.save(book));
    }

    @Override
    @Cacheable("allBooks")
    public List<BookDto.BookResponse> getAllBooks() {
        return bookRepository.findByActiveTrue().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "booksById", key = "#bookId")
    public BookDto.BookResponse getBookById(Long bookId) {
        return mapToResponse(findBookOrThrow(bookId));
    }

    @Override
    public BookDto.BookResponse getBookByIsbn(String isbn) {
        return mapToResponse(bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNestException("Book not found with ISBN: " + isbn)));
    }

    @Override
    public List<BookDto.BookResponse> searchBooks(String keyword) {
        return bookRepository.searchByKeyword(keyword).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getByGenre(String genre) {
        return bookRepository.findByGenreToken(genre).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getFeaturedBooks() {
        return bookRepository.findByFeaturedTrue().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getNewArrivals() {
        return bookRepository.findNewArrivals().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getTopRated() {
        return bookRepository.findTopRated().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getByPriceRange(Double min, Double max) {
        return bookRepository.findByPriceBetween(min, max).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"allBooks", "booksById"}, allEntries = true)
    public BookDto.BookResponse updateBook(Long bookId, BookDto.BookRequest request) {
        Book book = findBookOrThrow(bookId);
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setGenre(request.getGenre());
        book.setPublisher(request.getPublisher());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setDescription(request.getDescription());
        book.setCoverImageUrl(request.getCoverImageUrl());
        book.setPublishedDate(request.getPublishedDate());
        book.setFeatured(request.isFeatured());
        return mapToResponse(bookRepository.save(book));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"allBooks", "booksById"}, allEntries = true)
    public void deleteBook(Long bookId) {
        Book book = findBookOrThrow(bookId);
        book.setActive(false);
        bookRepository.save(book);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"allBooks", "booksById"}, allEntries = true)
    public BookDto.BookResponse updateStock(Long bookId, Integer stock) {
        Book book = findBookOrThrow(bookId);
        book.setStock(stock);
        return mapToResponse(bookRepository.save(book));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"allBooks", "booksById"}, allEntries = true)
    public BookDto.BookResponse updateRating(Long bookId, Double rating) {
        Book book = findBookOrThrow(bookId);
        book.setRating(rating);
        return mapToResponse(bookRepository.save(book));
    }

    @Override
    public List<BookDto.BookResponse> getLowStockBooks(Integer threshold) {
        return bookRepository.findLowStockBooks(threshold).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BookDto.BookResponse> getOutOfStockBooks() {
        return bookRepository.findOutOfStockBooks().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private Book findBookOrThrow(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNestException("Book not found with id: " + bookId));
    }

    private BookDto.BookResponse mapToResponse(Book book) {
        return BookDto.BookResponse.builder()
                .bookId(book.getBookId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .genre(book.getGenre())
                .publisher(book.getPublisher())
                .price(book.getPrice())
                .stock(book.getStock())
                .rating(book.getRating())
                .description(book.getDescription())
                .coverImageUrl(book.getCoverImageUrl())
                .publishedDate(book.getPublishedDate())
                .featured(book.isFeatured())
                .active(book.isActive())
                .inStock(book.getStock() > 0)
                .build();
    }
}
