package dev.arcanus.api_store.domain.exceptions;

/**
 * Violação de regra de negócio. Mapeada para HTTP 409.
 */
public class BusinesStoreException extends GlobalStoreException {

    public BusinesStoreException(String message) {
        super(message);
    }
}
