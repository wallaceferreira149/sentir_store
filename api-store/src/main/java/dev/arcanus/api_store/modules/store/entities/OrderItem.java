package dev.arcanus.api_store.modules.store.entities;

public class OrderItem {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CustomerOrderStatus status = CustomerOrderStatus.DRAFT;

    public void confirm() {
        this.status = status.requireTransitionTo(CustomerOrderStatus.CONFIRMED);
    }

    public void cancel() {
        this.status = status.requireTransitionTo(CustomerOrderStatus.CANCELLED);
    }
}
