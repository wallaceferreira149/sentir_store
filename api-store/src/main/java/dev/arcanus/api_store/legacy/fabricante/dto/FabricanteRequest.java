package dev.arcanus.api_store.legacy.fabricante.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FabricanteRequest(
        @NotBlank @Size(max = 160) String nome,
        @Size(max = 160) String contato,
        @Min(value = 1, message = "O mínimo deve ser ao menos 1 peça") Integer minimoPadrao) {
}
