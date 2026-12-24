package dev.arcanus.api_store.legacy.auth.dto;

import dev.arcanus.api_store.modules.auth.value_objects.Role;

import java.util.UUID;

public record UsuarioResumo(
        UUID id,
        String nome,
        String email,
        Role papel,
        UUID lojaId,
        String lojaNome) {
}
