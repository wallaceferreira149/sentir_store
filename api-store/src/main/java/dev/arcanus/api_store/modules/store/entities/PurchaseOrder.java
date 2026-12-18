package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder extends BaseEntity {

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "total_cost_cents"))
    private Money totalCost;

    private Instant paidAt;

    protected PurchaseOrder() {}

    private PurchaseOrder() {

    }

    public void place(Instant plaidAt) {
        if (totalPieces() < )
    }
}
