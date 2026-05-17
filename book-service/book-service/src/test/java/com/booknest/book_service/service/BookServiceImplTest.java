package com.booknest.book_service.service;

import com.booknest.book_service.dto.BookDto;
import com.booknest.book_service.entity.Book;
import com.booknest.book_service.exception.BookNestException;
import com.booknest.book_service.repository.BookRepository;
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
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void addBookThrowsWhenDuplicateIsbn() {
        BookDto.BookRequest req = BookDto.BookRequest.builder()
                .title("T").author("A").isbn("ISBN-1").genre("G").price(100.0).stock(2).build();
        when(bookRepository.findByIsbn("ISBN-1")).thenReturn(Optional.of(Book.builder().bookId(1L).build()));

        assertThrows(BookNestException.class, () -> bookService.addBook(req));
    }

    @Test
    void addAndUpdateBookWorks() {
        BookDto.BookRequest req = BookDto.BookRequest.builder()
                .title("T1").author("A1").isbn("I1").genre("G").price(100.0).stock(5).build();
        when(bookRepository.findByIsbn("I1")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

        BookDto.BookResponse added = bookService.addBook(req);
        assertEquals("T1", added.getTitle());

        Book existing = Book.builder().bookId(9L).title("old").author("x").genre("g").price(1.0).stock(1).active(true).build();
        when(bookRepository.findById(9L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(existing)).thenReturn(existing);

        BookDto.BookRequest updateReq = BookDto.BookRequest.builder()
                .title("T2").author("A2").isbn("I2").genre("G2").price(120.0).stock(3).build();
        BookDto.BookResponse updated = bookService.updateBook(9L, updateReq);
        assertEquals("T2", updated.getTitle());
        assertEquals(3, updated.getStock());
    }

    @Test
    void getAndDeletePaths() {
        Book existing = Book.builder().bookId(5L).title("t").author("a").genre("g").price(10.0).stock(0).active(true).build();
        when(bookRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(existing)).thenReturn(existing);
        when(bookRepository.findByActiveTrue()).thenReturn(List.of(existing));

        assertEquals(1, bookService.getAllBooks().size());
        assertFalse(bookService.getBookById(5L).isInStock());

        bookService.deleteBook(5L);
        assertFalse(existing.isActive());
    }

    @Test
    void queryMethodsAndUpdateMethodsWork() {
        Book existing = Book.builder()
                .bookId(12L).title("Java").author("Author").isbn("ISBN-12").genre("Tech")
                .price(20.0).stock(10).rating(3.0).active(true).build();

        when(bookRepository.findByIsbn("ISBN-12")).thenReturn(Optional.of(existing));
        when(bookRepository.searchByKeyword("Java")).thenReturn(List.of(existing));
        when(bookRepository.findByGenreToken("Tech")).thenReturn(List.of(existing));
        when(bookRepository.findByAuthorContainingIgnoreCase("Author")).thenReturn(List.of(existing));
        when(bookRepository.findByFeaturedTrue()).thenReturn(List.of(existing));
        when(bookRepository.findNewArrivals()).thenReturn(List.of(existing));
        when(bookRepository.findTopRated()).thenReturn(List.of(existing));
        when(bookRepository.findByPriceBetween(10.0, 30.0)).thenReturn(List.of(existing));
        when(bookRepository.findLowStockBooks(5)).thenReturn(List.of(existing));
        when(bookRepository.findOutOfStockBooks()).thenReturn(List.of(existing));

        when(bookRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(existing)).thenReturn(existing);

        assertEquals("ISBN-12", bookService.getBookByIsbn("ISBN-12").getIsbn());
        assertEquals(1, bookService.searchBooks("Java").size());
        assertEquals(1, bookService.getByGenre("Tech").size());
        assertEquals(1, bookService.getByAuthor("Author").size());
        assertEquals(1, bookService.getFeaturedBooks().size());
        assertEquals(1, bookService.getNewArrivals().size());
        assertEquals(1, bookService.getTopRated().size());
        assertEquals(1, bookService.getByPriceRange(10.0, 30.0).size());
        assertEquals(1, bookService.getLowStockBooks(5).size());
        assertEquals(1, bookService.getOutOfStockBooks().size());

        assertEquals(25, bookService.updateStock(12L, 25).getStock());
        assertEquals(4.7, bookService.updateRating(12L, 4.7).getRating());
    }

    @Test
    void throwsWhenBookNotFound() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());
        when(bookRepository.findByIsbn("missing")).thenReturn(Optional.empty());

        assertThrows(BookNestException.class, () -> bookService.getBookById(999L));
        assertThrows(BookNestException.class, () -> bookService.getBookByIsbn("missing"));
        assertThrows(BookNestException.class, () -> bookService.updateStock(999L, 5));
    }
}
