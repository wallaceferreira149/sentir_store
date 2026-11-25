package dev.arcanus.api_store.usuario.dto;

import dev.arcanus.api_store.usuario.entity.Papel;

import java.time.Instant;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email,
        Papel papel,
        boolean ativo,
        UUID lojaId,
        String lojaNome,
        Instant criadoEm) {
}
