package dev.arcanus.api_store.legacy.cliente.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteAtualizacaoRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotBlank String telefone) {
}
