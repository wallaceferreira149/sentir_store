package dev.arcanus.api_store.legacy.cliente.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotBlank String telefone,
        @AssertTrue(message = "É necessário registrar o consentimento LGPD") boolean consentimento,
        @Size(max = 500) String consentimentoTexto,
        @Valid EnderecoRequest endereco) {
}
