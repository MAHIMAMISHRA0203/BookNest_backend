package com.auth_service.authService.service;

import com.auth_service.authService.dto.AuthDto;
import com.auth_service.authService.entity.User;
import com.auth_service.authService.exception.BookNestException;
import com.auth_service.authService.repository.UserRepository;
import com.auth_service.authService.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerReturnsAuthResponseWhenEmailIsNew() {
        AuthDto.RegisterRequest request = AuthDto.RegisterRequest.builder()
                .fullName("Test User")
                .email("test@example.com")
                .password("secret123")
                .mobile("9999999999")
                .build();

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(i -> {
            User user = i.getArgument(0);
            user.setUserId(10L);
            return user;
        });
        when(jwtUtil.generateToken(10L, "test@example.com", "CUSTOMER")).thenReturn("access-token");
        when(jwtUtil.generateRefreshToken(10L)).thenReturn("refresh-token");

        AuthDto.AuthResponse response = authService.register(request);

        assertEquals("access-token", response.getToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals("Registration successful", response.getMessage());
        assertEquals("CUSTOMER", response.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerThrowsWhenEmailAlreadyExists() {
        AuthDto.RegisterRequest request = AuthDto.RegisterRequest.builder()
                .email("dup@example.com")
                .build();
        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        BookNestException ex = assertThrows(BookNestException.class, () -> authService.register(request));
        assertTrue(ex.getMessage().contains("Email already registered"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginReturnsAuthResponseForValidCredentials() {
        AuthDto.LoginRequest request = new AuthDto.LoginRequest("user@example.com", "plain");
        User user = buildUser(1L, "user@example.com", true, User.Role.CUSTOMER);
        user.setPasswordHash("hash");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("plain", "hash")).thenReturn(true);
        when(jwtUtil.generateToken(1L, "user@example.com", "CUSTOMER")).thenReturn("token");
        when(jwtUtil.generateRefreshToken(1L)).thenReturn("refresh");

        AuthDto.AuthResponse response = authService.login(request);

        assertEquals("token", response.getToken());
        assertEquals("refresh", response.getRefreshToken());
        assertEquals("Login successful", response.getMessage());
    }

    @Test
    void loginThrowsWhenUserNotFound() {
        when(userRepository.findByEmail("x@example.com")).thenReturn(Optional.empty());

        BookNestException ex = assertThrows(
                BookNestException.class,
                () -> authService.login(new AuthDto.LoginRequest("x@example.com", "pass"))
        );
        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void loginThrowsWhenUserSuspended() {
        User user = buildUser(2L, "s@example.com", false, User.Role.CUSTOMER);
        when(userRepository.findByEmail("s@example.com")).thenReturn(Optional.of(user));

        BookNestException ex = assertThrows(
                BookNestException.class,
                () -> authService.login(new AuthDto.LoginRequest("s@example.com", "pass"))
        );
        assertTrue(ex.getMessage().contains("Account is suspended"));
    }

    @Test
    void loginThrowsWhenPasswordDoesNotMatch() {
        User user = buildUser(3L, "p@example.com", true, User.Role.CUSTOMER);
        user.setPasswordHash("hash");

        when(userRepository.findByEmail("p@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        BookNestException ex = assertThrows(
                BookNestException.class,
                () -> authService.login(new AuthDto.LoginRequest("p@example.com", "wrong"))
        );
        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void validateTokenDelegatesToJwtUtil() {
        when(jwtUtil.validateToken("abc")).thenReturn(true);
        assertTrue(authService.validateToken("abc"));
    }

    @Test
    void refreshTokenReturnsNewAccessTokenWhenRefreshTokenValid() {
        User user = buildUser(8L, "r@example.com", true, User.Role.ADMIN);
        when(jwtUtil.validateToken("refresh")).thenReturn(true);
        when(jwtUtil.extractUserId("refresh")).thenReturn(8L);
        when(userRepository.findById(8L)).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(8L, "r@example.com", "ADMIN")).thenReturn("new-access");

        String token = authService.refreshToken("refresh");
        assertEquals("new-access", token);
    }

    @Test
    void refreshTokenThrowsWhenRefreshTokenInvalid() {
        when(jwtUtil.validateToken("bad")).thenReturn(false);
        BookNestException ex = assertThrows(BookNestException.class, () -> authService.refreshToken("bad"));
        assertEquals("Invalid or expired refresh token", ex.getMessage());
    }

    @Test
    void changePasswordUpdatesHashWhenOldPasswordMatches() {
        User user = buildUser(4L, "c@example.com", true, User.Role.CUSTOMER);
        user.setPasswordHash("oldHash");
        AuthDto.ChangePasswordRequest request = new AuthDto.ChangePasswordRequest("old", "newPass");

        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("newPass")).thenReturn("newHash");

        authService.changePassword(4L, request);

        assertEquals("newHash", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordThrowsWhenOldPasswordWrong() {
        User user = buildUser(5L, "c2@example.com", true, User.Role.CUSTOMER);
        user.setPasswordHash("oldHash");

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "oldHash")).thenReturn(false);

        BookNestException ex = assertThrows(
                BookNestException.class,
                () -> authService.changePassword(5L, new AuthDto.ChangePasswordRequest("wrong", "new"))
        );
        assertEquals("Current password is incorrect", ex.getMessage());
    }

    @Test
    void getProfileReturnsMappedDto() {
        User user = buildUser(6L, "profile@example.com", true, User.Role.CUSTOMER);
        user.setProvider("LOCAL");
        when(userRepository.findById(6L)).thenReturn(Optional.of(user));

        AuthDto.UserProfileDto dto = authService.getProfile(6L);

        assertEquals(6L, dto.getUserId());
        assertEquals("profile@example.com", dto.getEmail());
        assertEquals("CUSTOMER", dto.getRole());
    }

    @Test
    void updateProfileUpdatesOnlyProvidedFields() {
        User user = buildUser(7L, "up@example.com", true, User.Role.CUSTOMER);
        user.setMobile("111");
        AuthDto.UpdateProfileRequest request = new AuthDto.UpdateProfileRequest("Updated Name", null);

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        AuthDto.UserProfileDto dto = authService.updateProfile(7L, request);

        assertEquals("Updated Name", dto.getFullName());
        assertEquals("111", dto.getMobile());
    }

    @Test
    void deleteAccountRemovesExistingUser() {
        when(userRepository.existsById(9L)).thenReturn(true);
        authService.deleteAccount(9L);
        verify(userRepository).deleteById(9L);
    }

    @Test
    void deleteAccountThrowsWhenUserMissing() {
        when(userRepository.existsById(99L)).thenReturn(false);
        BookNestException ex = assertThrows(BookNestException.class, () -> authService.deleteAccount(99L));
        assertEquals("User not found", ex.getMessage());
    }

    @Test
    void getAllCustomersMapsDtos() {
        User a = buildUser(11L, "a@example.com", true, User.Role.CUSTOMER);
        User b = buildUser(12L, "b@example.com", false, User.Role.CUSTOMER);
        when(userRepository.findAllByRole(User.Role.CUSTOMER)).thenReturn(List.of(a, b));

        List<AuthDto.UserProfileDto> result = authService.getAllCustomers();
        assertEquals(2, result.size());
        assertEquals("a@example.com", result.get(0).getEmail());
        assertEquals("b@example.com", result.get(1).getEmail());
    }

    @Test
    void suspendAndActivateUserUpdateActiveFlag() {
        User user = buildUser(13L, "toggle@example.com", true, User.Role.CUSTOMER);
        when(userRepository.findById(13L)).thenReturn(Optional.of(user));

        authService.suspendUser(13L);
        assertFalse(user.isActive());

        authService.activateUser(13L);
        assertTrue(user.isActive());

        verify(userRepository, times(2)).save(user);
    }

    private User buildUser(Long id, String email, boolean active, User.Role role) {
        return User.builder()
                .userId(id)
                .fullName("Name")
                .email(email)
                .passwordHash("hash")
                .role(role)
                .provider("LOCAL")
                .mobile("9999999999")
                .active(active)
                .build();
    }
}
