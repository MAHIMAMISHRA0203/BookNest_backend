package com.auth_service.authService.controller;


import com.auth_service.authService.dto.AuthDto;
import com.auth_service.authService.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth Service", description = "User authentication and profile management APIs")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new customer account")
    public ResponseEntity<AuthDto.AuthResponse> register(@Valid @RequestBody AuthDto.RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthDto.AuthResponse> login(@Valid @RequestBody AuthDto.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout current user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a JWT token")
    public ResponseEntity<Map<String, Boolean>> validate(@RequestParam String token) {
        return ResponseEntity.ok(Map.of("valid", authService.validateToken(token)));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token using refresh token")
    public ResponseEntity<Map<String, String>> refresh(@RequestParam String refreshToken) {
        String newToken = authService.refreshToken(refreshToken);
        return ResponseEntity.ok(Map.of("token", newToken));
    }

    @GetMapping("/profile/{userId}")
    @Operation(summary = "Get user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AuthDto.UserProfileDto> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(authService.getProfile(userId));
    }

    @PutMapping("/profile/{userId}")
    @Operation(summary = "Update user profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<AuthDto.UserProfileDto> updateProfile(
            @PathVariable Long userId,
            @RequestBody AuthDto.UpdateProfileRequest request) {
        return ResponseEntity.ok(authService.updateProfile(userId, request));
    }

    @PutMapping("/change-password/{userId}")
    @Operation(summary = "Change user password", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> changePassword(
            @PathVariable Long userId,
            @Valid @RequestBody AuthDto.ChangePasswordRequest request) {
        authService.changePassword(userId, request);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @DeleteMapping("/account/{userId}")
    @Operation(summary = "Delete user account", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> deleteAccount(@PathVariable Long userId) {
        authService.deleteAccount(userId);
        return ResponseEntity.ok(Map.of("message", "Account deleted successfully"));
    }

    // Admin endpoints
    @GetMapping("/admin/customers")
    @Operation(summary = "Admin: Get all customers", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<AuthDto.UserProfileDto>> getAllCustomers() {
        return ResponseEntity.ok(authService.getAllCustomers());
    }

    @PutMapping("/admin/suspend/{userId}")
    @Operation(summary = "Admin: Suspend a user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> suspendUser(@PathVariable Long userId) {
        authService.suspendUser(userId);
        return ResponseEntity.ok(Map.of("message", "User suspended"));
    }

    @PutMapping("/admin/activate/{userId}")
    @Operation(summary = "Admin: Activate a user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Map<String, String>> activateUser(@PathVariable Long userId) {
        authService.activateUser(userId);
        return ResponseEntity.ok(Map.of("message", "User activated"));
    }
}
