package com.example.gateway.filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthFilterTest {

    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp() {
        jwtAuthFilter = new JwtAuthFilter();
        ReflectionTestUtils.setField(jwtAuthFilter, "jwtSecret",
                "booknest-super-secret-key-minimum-256-bits-long-for-hs256-algorithm");
    }

    @Test
    void shouldReturnUnauthorizedWhenAuthorizationHeaderMissing() {
        ServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/books").build());

        jwtAuthFilter.apply(new JwtAuthFilter.Config())
                .filter(exchange, e -> Mono.empty())
                .block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void shouldReturnUnauthorizedForInvalidToken() {
        ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/books")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.here")
                        .build()
        );

        jwtAuthFilter.apply(new JwtAuthFilter.Config())
                .filter(exchange, e -> Mono.empty())
                .block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertNotNull(exchange.getResponse().getHeaders().getFirst("X-Auth-Error"));
    }

    @Test
    void shouldSetUserHeadersForValidToken() {
        String token = io.jsonwebtoken.Jwts.builder()
                .setSubject("11")
                .claim("role", "CUSTOMER")
                .claim("email", "u@example.com")
                .signWith(io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        "booknest-super-secret-key-minimum-256-bits-long-for-hs256-algorithm".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                        io.jsonwebtoken.SignatureAlgorithm.HS256)
                .compact();

        ServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/books")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .build()
        );

        GatewayFilterChain chain = chainedExchange -> {
            assertEquals("11", chainedExchange.getRequest().getHeaders().getFirst("X-User-Id"));
            assertEquals("CUSTOMER", chainedExchange.getRequest().getHeaders().getFirst("X-User-Role"));
            assertEquals("u@example.com", chainedExchange.getRequest().getHeaders().getFirst("X-User-Email"));
            return Mono.empty();
        };

        jwtAuthFilter.apply(new JwtAuthFilter.Config())
                .filter(exchange, chain)
                .block();
    }
}
