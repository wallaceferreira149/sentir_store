package dev.arcanus.api_store.legacy.fabricante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RepresentanteRequest(
        @NotBlank @Size(max = 160) String nome,
        @Size(max = 20) String telefone) {
}
