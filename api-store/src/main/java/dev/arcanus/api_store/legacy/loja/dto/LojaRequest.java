package dev.arcanus.api_store.legacy.loja.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LojaRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotBlank @Pattern(regexp = "\\d{14}", message = "CNPJ deve conter 14 dígitos") String cnpj,
        @Size(max = 255) String endereco,
        @Size(max = 20) String telefone,
        @Size(max = 120) String chavePix) {
}
