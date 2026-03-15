package com.pharmacy.application;

import com.pharmacy.api.dto.AuthDtos;
import com.pharmacy.domain.model.UserAccount;
import com.pharmacy.domain.repository.UserAccountRepository;
import com.pharmacy.infrastructure.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void register(AuthDtos.RegisterRequest request) {
        if (userAccountRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }
        var user = UserAccount.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .enabled(true)
                .build();
        userAccountRepository.save(user);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        var user = userAccountRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        var token = jwtService.generateToken(
                user.getEmail(),
                Map.of("uid", user.getId())
        );
        var refresh = jwtService.generateRefreshToken(
                user.getEmail(),
                Map.of("uid", user.getId(), "type", "refresh"),
                60L * 60L * 24L * 7L // 7 дней
        );
        return new AuthDtos.AuthResponse(token, refresh);
    }

    public AuthDtos.AuthResponse refresh(String refreshToken) {
        var claims = jwtService.parse(refreshToken);
        Object type = claims.get("type");
        if (!"refresh".equals(type)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        String email = claims.getSubject();
        Optional<UserAccount> userOpt = userAccountRepository.findByEmailIgnoreCase(email);
        var user = userOpt.orElseThrow(() -> new IllegalArgumentException("User not found"));

        var newAccess = jwtService.generateToken(
                user.getEmail(),
                Map.of("uid", user.getId())
        );
        var newRefresh = jwtService.generateRefreshToken(
                user.getEmail(),
                Map.of("uid", user.getId(), "type", "refresh"),
                60L * 60L * 24L * 7L
        );
        return new AuthDtos.AuthResponse(newAccess, newRefresh);
    }
}

