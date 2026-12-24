package dev.arcanus.api_store.legacy.comum;

/**
 * Conta temporariamente bloqueada por excesso de tentativas. Mapeada para HTTP 423.
 */
public class ContaBloqueadaException extends RuntimeException {

    public ContaBloqueadaException(String mensagem) {
        super(mensagem);
    }
}
