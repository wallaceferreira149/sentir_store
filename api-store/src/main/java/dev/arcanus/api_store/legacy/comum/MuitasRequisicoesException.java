package dev.arcanus.api_store.legacy.comum;

/**
 * Limite de requisições excedido. Mapeada para HTTP 429.
 */
public class MuitasRequisicoesException extends RuntimeException {

    public MuitasRequisicoesException(String mensagem) {
        super(mensagem);
    }
}
