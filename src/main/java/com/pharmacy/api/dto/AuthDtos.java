package com.pharmacy.api.dto;

public class AuthDtos {

    public record RegisterRequest(
            String email,
            String password,
            String fullName
    ) {
    }

    public record LoginRequest(
            String email,
            String password
    ) {
    }

    public record AuthResponse(
            String accessToken,
            String refreshToken
    ) {
    }
}

