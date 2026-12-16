package dev.arcanus.api_store.comum;

import dev.arcanus.api_store.domain.exceptions.RegraNegocioException;
import dev.arcanus.api_store.usuario.entity.Papel;

import java.util.UUID;

/**
 * Usuário autenticado extraído do JWT. {@code lojaId} é nulo apenas para ADMIN.
 */
public record CurrentUser(UUID id, Papel papel, UUID lojaId) {

    public boolean isAdmin() {
        return papel == Papel.ADMIN;
    }

    /**
     * Loja efetiva do usuário. Para ADMIN sem loja, lança exceção de regra.
     */
    public UUID lojaObrigatoria() {
        if (lojaId == null) {
            throw new RegraNegocioException("loja-obrigatoria", "Este recurso exige um usuário vinculado a uma loja.");
        }
        return lojaId;
    }
}
