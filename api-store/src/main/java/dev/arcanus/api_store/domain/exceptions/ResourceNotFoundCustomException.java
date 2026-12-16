package dev.arcanus.api_store.domain.exceptions;

/**
 * Recurso inexistente ou invisível para o usuário. Mapeada para HTTP 404.
 */
public class ResourceNotFoundCustomException extends RuntimeException {

    public ResourceNotFoundCustomException(String recurso, Object id) {
        super("%s não encontrado: %s".formatted(recurso, id));
    }

    public ResourceNotFoundCustomException(String mensagem) {
        super(mensagem);
    }
}
