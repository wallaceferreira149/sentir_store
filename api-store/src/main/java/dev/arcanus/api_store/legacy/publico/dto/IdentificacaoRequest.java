package dev.arcanus.api_store.legacy.publico.dto;

import jakarta.validation.constraints.NotBlank;

public record IdentificacaoRequest(
        @NotBlank String telefone,
        @NotBlank String codigo) {
}
