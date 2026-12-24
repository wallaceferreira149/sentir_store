package dev.arcanus.api_store.legacy.usuario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetSenhaRequest(
        @NotBlank @Size(min = 8, max = 100, message = "A senha deve ter ao menos 8 caracteres") String senha) {
}
