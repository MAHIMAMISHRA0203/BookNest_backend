package com.auth_service.authService.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", "thisIsASuperLongSecretKeyForJwtSigning123456");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpiration", 3_600_000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpiration", 7_200_000L);
    }

    @Test
    void generateTokenAndExtractClaimsWorks() {
        String token = jwtUtil.generateToken(1L, "user@example.com", "CUSTOMER");

        assertTrue(jwtUtil.validateToken(token));
        assertEquals(1L, jwtUtil.extractUserId(token));

        Claims claims = jwtUtil.extractAllClaims(token);
        assertEquals("user@example.com", claims.get("email", String.class));
        assertEquals("CUSTOMER", claims.get("role", String.class));
        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    void generateRefreshTokenProducesValidTokenWithSubject() {
        String refreshToken = jwtUtil.generateRefreshToken(42L);

        assertTrue(jwtUtil.validateToken(refreshToken));
        assertEquals(42L, jwtUtil.extractUserId(refreshToken));
    }

    @Test
    void validateTokenReturnsFalseForInvalidToken() {
        assertFalse(jwtUtil.validateToken("not-a-jwt"));
    }
}
