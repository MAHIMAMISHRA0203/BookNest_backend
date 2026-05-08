package com.auth_service.authService.service;

import com.auth_service.authService.dto.AuthDto;

import java.util.List;

public interface AuthService {
    AuthDto.AuthResponse register(AuthDto.RegisterRequest request);
    AuthDto.AuthResponse login(AuthDto.LoginRequest request);
    void logout(String token);
    boolean validateToken(String token);
    String refreshToken(String refreshToken);
    void changePassword(Long userId, AuthDto.ChangePasswordRequest request);
    AuthDto.UserProfileDto getProfile(Long userId);
    AuthDto.UserProfileDto updateProfile(Long userId, AuthDto.UpdateProfileRequest request);
    void deleteAccount(Long userId);
    List<AuthDto.UserProfileDto> getAllCustomers();
    void suspendUser(Long userId);
    void activateUser(Long userId);
}
