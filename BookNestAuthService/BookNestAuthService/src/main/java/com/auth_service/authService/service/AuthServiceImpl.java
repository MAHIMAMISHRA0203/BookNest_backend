package com.auth_service.authService.service;


import com.auth_service.authService.dto.AuthDto;
import com.auth_service.authService.entity.User;
import com.auth_service.authService.exception.BookNestException;
import com.auth_service.authService.repository.UserRepository;
import com.auth_service.authService.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BookNestException("Email already registered: " + request.getEmail());
        }
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.CUSTOMER)
                .provider("LOCAL")
                .mobile(request.getMobile())
                .active(true)
                .build();
        user = userRepository.save(user);
        String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUserId());
        return AuthDto.AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .message("Registration successful")
                .build();
    }

    @Override
    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BookNestException("Invalid email or password"));
        if (!user.isActive()) {
            throw new BookNestException("Account is suspended. Please contact support.");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BookNestException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUserId());
        return AuthDto.AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .message("Login successful")
                .build();
    }

    @Override
    public void logout(String token) {
        // Token blacklisting can be implemented via Redis in production
        // For now, stateless JWT — client simply discards the token
    }

    @Override
    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    @Override
    public String refreshToken(String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BookNestException("Invalid or expired refresh token");
        }
        Long userId = jwtUtil.extractUserId(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BookNestException("User not found"));
        return jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole().name());
    }

    @Override
    @Transactional
    public void changePassword(Long userId, AuthDto.ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BookNestException("User not found"));
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BookNestException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public AuthDto.UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BookNestException("User not found"));
        return mapToProfileDto(user);
    }

    @Override
    @Transactional
    public AuthDto.UserProfileDto updateProfile(Long userId, AuthDto.UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BookNestException("User not found"));
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getMobile() != null) user.setMobile(request.getMobile());
        return mapToProfileDto(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteAccount(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new BookNestException("User not found");
        }
        userRepository.deleteById(userId);
    }

    @Override
    public List<AuthDto.UserProfileDto> getAllCustomers() {
        return userRepository.findAllByRole(User.Role.CUSTOMER)
                .stream().map(this::mapToProfileDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void suspendUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BookNestException("User not found"));
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BookNestException("User not found"));
        user.setActive(true);
        userRepository.save(user);
    }

    private AuthDto.UserProfileDto mapToProfileDto(User user) {
        return AuthDto.UserProfileDto.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .role(user.getRole().name())
                .provider(user.getProvider())
                .active(user.isActive())
                .build();
    }
}