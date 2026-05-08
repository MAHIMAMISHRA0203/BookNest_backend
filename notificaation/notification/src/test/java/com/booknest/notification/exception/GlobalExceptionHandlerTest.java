package com.booknest.notification.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBusinessException() {
        ResponseEntity<Map<String, Object>> response = handler.handle(new BookNestException("notify error"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("notify error", response.getBody().get("message"));
    }

    @Test
    void handlesGenericException() {
        ResponseEntity<Map<String, Object>> response = handler.generic(new RuntimeException("boom"));
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Internal server error", response.getBody().get("message"));
    }
}
