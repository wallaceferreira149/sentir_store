package dev.arcanus.api_store.legacy.usuario.dto;

import dev.arcanus.api_store.modules.auth.value_objects.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UsuarioRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Size(min = 8, max = 100, message = "A senha deve ter ao menos 8 caracteres") String senha,
        @NotNull Role papel,
        UUID lojaId) {
}
