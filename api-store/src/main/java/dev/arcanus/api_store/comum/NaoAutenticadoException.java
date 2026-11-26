package dev.arcanus.api_store.comum;

/**
 * Sessão ausente, expirada ou inválida. Mapeada para HTTP 401.
 */
public class NaoAutenticadoException extends RuntimeException {

    public NaoAutenticadoException(String mensagem) {
        super(mensagem);
    }
}
