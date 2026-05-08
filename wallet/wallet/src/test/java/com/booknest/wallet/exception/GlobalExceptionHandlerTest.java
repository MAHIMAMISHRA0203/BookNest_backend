package com.booknest.wallet.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesBusinessException() {
        ResponseEntity<Map<String, Object>> response = handler.handle(new BookNestException("wallet error"));
        assertEquals(400, response.getStatusCode().value());
        assertEquals("wallet error", response.getBody().get("message"));
    }

    @Test
    void handlesGenericException() {
        ResponseEntity<Map<String, Object>> response = handler.generic(new RuntimeException("boom"));
        assertEquals(500, response.getStatusCode().value());
        assertEquals("Internal error", response.getBody().get("message"));
    }
}
