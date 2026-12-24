package dev.arcanus.api_store.legacy.usuario.dto;

import dev.arcanus.api_store.modules.auth.value_objects.Role;

import java.time.Instant;
import java.util.UUID;

public record UsuarioResponse(
        UUID id,
        String nome,
        String email,
        Role papel,
        boolean ativo,
        UUID lojaId,
        String lojaNome,
        Instant criadoEm) {
}
