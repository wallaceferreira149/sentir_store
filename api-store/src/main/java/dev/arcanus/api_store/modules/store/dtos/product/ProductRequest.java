package dev.arcanus.api_store.modules.store.dtos.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.UUID;

// TODO: refatorar no modulo ADMIN
public record ProductRequest(
        @NotBlank @Size(max = 60) String codigo,
        @NotBlank @Size(max = 60) String cor,
        @NotBlank @Size(max = 20) String tamanho,
        @NotNull UUID categoriaId,
        @PositiveOrZero(message = "O custo não pode ser negativo") Long custo) {
}
