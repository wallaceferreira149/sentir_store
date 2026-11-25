package dev.arcanus.api_store.auth.dto;

import dev.arcanus.api_store.usuario.entity.Papel;

import java.util.UUID;

public record UsuarioResumo(
        UUID id,
        String nome,
        String email,
        Papel papel,
        UUID lojaId,
        String lojaNome) {
}
