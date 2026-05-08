package com.booknest.book_service.service;


import com.booknest.book_service.dto.BookDto;
import java.util.List;

public interface BookService {
    BookDto.BookResponse addBook(BookDto.BookRequest request);
    List<BookDto.BookResponse> getAllBooks();
    BookDto.BookResponse getBookById(Long bookId);
    BookDto.BookResponse getBookByIsbn(String isbn);
    List<BookDto.BookResponse> searchBooks(String keyword);
    List<BookDto.BookResponse> getByGenre(String genre);
    List<BookDto.BookResponse> getByAuthor(String author);
    List<BookDto.BookResponse> getFeaturedBooks();
    List<BookDto.BookResponse> getNewArrivals();
    List<BookDto.BookResponse> getTopRated();
    List<BookDto.BookResponse> getByPriceRange(Double min, Double max);
    BookDto.BookResponse updateBook(Long bookId, BookDto.BookRequest request);
    void deleteBook(Long bookId);
    BookDto.BookResponse updateStock(Long bookId, Integer stock);
    BookDto.BookResponse updateRating(Long bookId, Double rating);
    List<BookDto.BookResponse> getLowStockBooks(Integer threshold);
    List<BookDto.BookResponse> getOutOfStockBooks();
}
