package dev.arcanus.api_store.usuario.dto;

import jakarta.validation.constraints.NotNull;

public record StatusUsuarioRequest(@NotNull Boolean ativo) {
}
