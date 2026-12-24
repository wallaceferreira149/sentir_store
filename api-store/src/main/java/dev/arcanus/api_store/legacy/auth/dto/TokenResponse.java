package dev.arcanus.api_store.legacy.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UsuarioResumo usuario) {
}
