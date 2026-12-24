package dev.arcanus.api_store.legacy.usuario.repository;

import dev.arcanus.api_store.legacy.usuario.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void deleteByUsuarioId(UUID usuarioId);
}
