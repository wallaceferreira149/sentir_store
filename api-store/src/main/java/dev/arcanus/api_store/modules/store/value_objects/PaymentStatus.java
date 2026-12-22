package dev.arcanus.api_store.modules.store.value_objects;

import jakarta.persistence.Embeddable;

public enum PaymentStatus {
    NOT_DUE,
    PENDING,
    PARTIAL,
    SETTLED
}
