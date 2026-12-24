package dev.arcanus.api_store.legacy.usuario.dto;

import jakarta.validation.constraints.NotNull;

public record StatusUsuarioRequest(@NotNull Boolean ativo) {
}
