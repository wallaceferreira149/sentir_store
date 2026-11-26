package dev.arcanus.api_store.catalogo.dto;

import dev.arcanus.api_store.catalogo.entity.CatalogoStatus;
import jakarta.validation.constraints.NotNull;

public record StatusCatalogoRequest(@NotNull CatalogoStatus status) {
}
