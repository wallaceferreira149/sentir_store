package dev.arcanus.api_store.modules.store.entities;

public class OrderItem {

     public void confirm() {
        this.status = status.requireTransitionTo(CustomerOrderStatus.CONFIRMED);
    }

    public void cancel() {
        this.status = status.requireTransitionTo(CustomerOrderStatus.CANCELLED);
    }
}
