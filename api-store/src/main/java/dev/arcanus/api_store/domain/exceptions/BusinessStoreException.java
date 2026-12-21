package dev.arcanus.api_store.domain.exceptions;

/**
 * Violação de regra de negócio. Mapeada para HTTP 409.
 */
public class BusinessStoreException extends GlobalStoreException {

    public BusinessStoreException(String message) {
        super(message);
    }
}
