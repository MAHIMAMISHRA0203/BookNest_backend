package com.auth_service.authService.security;

import com.auth_service.authService.entity.User;
import com.auth_service.authService.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${frontend.origin:http://localhost:4200}")
    private String frontendOrigin;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = oauth2User.getAttribute("email");
        if (email == null || email.isBlank()) {
            Object login = oauth2User.getAttribute("login");
            email = login != null ? login.toString() + "@users.noreply.github.com" : null;
        }
        if (email == null || email.isBlank()) {
            response.sendRedirect(frontendOrigin + "/login?oauthError=missing_email");
            return;
        }

        String name = oauth2User.getAttribute("name");
        if (name == null || name.isBlank()) {
            Object login = oauth2User.getAttribute("login");
            name = login != null ? login.toString() : "GitHub User";
        }

        final String resolvedEmail = email;
        final String resolvedName = name;

        User user = userRepository.findByEmail(resolvedEmail)
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName(resolvedName)
                        .email(resolvedEmail)
                        .passwordHash(null)
                        .role(User.Role.CUSTOMER)
                        .provider("GITHUB")
                        .mobile(null)
                        .active(true)
                        .build()));

        if (!user.isActive()) {
            response.sendRedirect(frontendOrigin + "/login?oauthError=inactive");
            return;
        }

        if (!"GITHUB".equalsIgnoreCase(user.getProvider())) {
            user.setProvider("GITHUB");
            user = userRepository.save(user);
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUserId());

        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendOrigin + "/auth/oauth-callback")
                .queryParam("token", token)
                .queryParam("refreshToken", refreshToken)
                .queryParam("userId", user.getUserId())
                .queryParam("fullName", user.getFullName())
                .queryParam("email", user.getEmail())
                .queryParam("role", user.getRole().name())
                .build()
                .toUriString();

        response.sendRedirect(redirectUrl);
    }
}
