package com.booknest.book_service.controller;

import com.booknest.book_service.dto.BookDto;
import com.booknest.book_service.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController controller;

    private BookDto.BookResponse sampleResponse() {
        return BookDto.BookResponse.builder().bookId(1L).title("Book").author("Author").stock(5).rating(4.0).build();
    }

    @Test
    void readEndpointsReturnOk() {
        when(bookService.getAllBooks()).thenReturn(List.of(sampleResponse()));
        when(bookService.getBookById(1L)).thenReturn(sampleResponse());
        when(bookService.getBookByIsbn("ISBN")).thenReturn(sampleResponse());
        when(bookService.searchBooks("java")).thenReturn(List.of(sampleResponse()));
        when(bookService.getByGenre("Tech")).thenReturn(List.of(sampleResponse()));
        when(bookService.getByAuthor("A")).thenReturn(List.of(sampleResponse()));
        when(bookService.getFeaturedBooks()).thenReturn(List.of(sampleResponse()));
        when(bookService.getNewArrivals()).thenReturn(List.of(sampleResponse()));
        when(bookService.getTopRated()).thenReturn(List.of(sampleResponse()));
        when(bookService.getByPriceRange(10.0, 20.0)).thenReturn(List.of(sampleResponse()));
        when(bookService.getLowStockBooks(5)).thenReturn(List.of(sampleResponse()));
        when(bookService.getOutOfStockBooks()).thenReturn(List.of(sampleResponse()));

        assertEquals(HttpStatus.OK, controller.getAllBooks().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getBookById(1L).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getBookByIsbn("ISBN").getStatusCode());
        assertEquals(HttpStatus.OK, controller.searchBooks("java").getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByGenre("Tech").getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByAuthor("A").getStatusCode());
        assertEquals(HttpStatus.OK, controller.getFeaturedBooks().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getNewArrivals().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getTopRated().getStatusCode());
        assertEquals(HttpStatus.OK, controller.getByPriceRange(10.0, 20.0).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getLowStockBooks(5).getStatusCode());
        assertEquals(HttpStatus.OK, controller.getOutOfStockBooks().getStatusCode());
    }

    @Test
    void writeEndpointsReturnExpectedStatuses() {
        BookDto.BookRequest request = BookDto.BookRequest.builder()
                .title("T").author("A").genre("G").price(10.0).stock(2).build();
        BookDto.StockUpdateRequest stockRequest = new BookDto.StockUpdateRequest(9);
        BookDto.RatingUpdateRequest ratingRequest = new BookDto.RatingUpdateRequest(4.5);

        when(bookService.addBook(request)).thenReturn(sampleResponse());
        when(bookService.updateBook(1L, request)).thenReturn(sampleResponse());
        when(bookService.updateStock(1L, 9)).thenReturn(sampleResponse());
        when(bookService.updateRating(1L, 4.5)).thenReturn(sampleResponse());

        ResponseEntity<BookDto.BookResponse> addResponse = controller.addBook(request);
        assertEquals(HttpStatus.CREATED, addResponse.getStatusCode());
        assertEquals(HttpStatus.OK, controller.updateBook(1L, request).getStatusCode());
        assertEquals(HttpStatus.OK, controller.updateStock(1L, stockRequest).getStatusCode());
        assertEquals(HttpStatus.OK, controller.updateRating(1L, ratingRequest).getStatusCode());

        ResponseEntity<Map<String, String>> deleteResponse = controller.deleteBook(1L);
        assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());
        assertEquals("Book deleted successfully", deleteResponse.getBody().get("message"));
        verify(bookService).deleteBook(1L);
    }
}
