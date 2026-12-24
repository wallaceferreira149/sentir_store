package dev.arcanus.api_store.legacy.categoria.dto;

import jakarta.validation.constraints.NotNull;

public record StatusCategoriaRequest(@NotNull Boolean ativo) {
}
