package com.booknest.book_service.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBusinessException() {
        ResponseEntity<Map<String, Object>> response = handler.handleBookNestException(new BookNestException("book error"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("book error", response.getBody().get("message"));
    }

    @Test
    void handlesGenericException() {
        ResponseEntity<Map<String, Object>> response = handler.handleGeneric(new RuntimeException("boom"));
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Internal server error", response.getBody().get("message"));
    }
}
