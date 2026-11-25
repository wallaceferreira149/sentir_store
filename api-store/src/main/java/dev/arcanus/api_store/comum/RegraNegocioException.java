package dev.arcanus.api_store.comum;

/**
 * Violação de regra de negócio. Mapeada para HTTP 409.
 */
public class RegraNegocioException extends RuntimeException {

    private final String codigo;

    public RegraNegocioException(String codigo, String mensagem) {
        super(mensagem);
        this.codigo = codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
