package dev.arcanus.api_store.comum;

/**
 * Limite de requisições excedido. Mapeada para HTTP 429.
 */
public class MuitasRequisicoesException extends RuntimeException {

    public MuitasRequisicoesException(String mensagem) {
        super(mensagem);
    }
}
