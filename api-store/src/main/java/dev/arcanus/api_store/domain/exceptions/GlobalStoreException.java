package dev.arcanus.api_store.domain.exceptions;

import org.springframework.http.ProblemDetail;

public class GlobalStoreException extends RuntimeException {

    protected GlobalStoreException(String message) {
        super(message);
    }
}
