package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;


//deve ter que ser alterada para item de escolha pois uma mems order pode não ter o pedido total
public enum OrderItemStatus {

    DRAFT,              // cliente escolhendo; tamanho e cor ainda editáveis
    CONFIRMED,          // disponibilidade e detalhes confirmados
    ORDERED,            // incluído no pedido fechado ao fabricante
    SHIPPED,            // fabricante enviou para a loja
    RECEIVED,           // confirmação de que o pedido chegou na loja
    READY_TO_DELIVERY,  // chegou à loja e foi separado para o cliente
    DELIVERED,
    CANCELLED,
    RETURNED;

    public boolean canTransitionTo(OrderItemStatus next) {
        if (next == null) return false;
        return switch (this) {
            case DRAFT             -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED         -> next == ORDERED || next == CANCELLED;
            case ORDERED           -> next == SHIPPED;   // cancelar aqui é decisão de negócio
            case SHIPPED           -> next == RECEIVED;
            case RECEIVED          -> next == READY_TO_DELIVERY;
            case READY_TO_DELIVERY -> next == DELIVERED;
            case DELIVERED         -> next == RETURNED;
            case CANCELLED, RETURNED -> false;
        };
    }

    public OrderItemStatus requireTransitionTo(OrderItemStatus next) {
        if (!canTransitionTo(next)) {
            throw new BusinessStoreException("Transição de status inválida: %s -> %s".formatted(this, next));
        }
        return next;
    }

    public boolean isTerminal() {
        return this == CANCELLED || this == RETURNED;
    }

    public boolean isEditable() {
        return this == DRAFT;
    }

    public boolean canBeCancelledByCustomer() {
        return this == DRAFT || this == CONFIRMED;
    }

    public boolean isBillable() { return this == ORDERED || this == SHIPPED || this == RECEIVED || this == DELIVERED; }
}
