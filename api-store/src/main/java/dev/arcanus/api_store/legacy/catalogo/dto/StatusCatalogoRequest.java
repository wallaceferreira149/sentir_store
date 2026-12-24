package dev.arcanus.api_store.legacy.catalogo.dto;

import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;
import jakarta.validation.constraints.NotNull;

public record StatusCatalogoRequest(@NotNull CatalogoStatus status) {
}
