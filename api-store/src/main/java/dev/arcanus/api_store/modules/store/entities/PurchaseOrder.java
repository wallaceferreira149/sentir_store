package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder extends BaseEntity {

    private static final int FISCAL_INVOICE_MAX = 100;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_id", nullable = false)
    private Catalog catalog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Manufacturer manufacturer;

    @OneToMany
    private List<CustomerOrder> orders = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, mappedBy = "purchaseOrder")
    private InboundShipment shipment;

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "total_cost_cents"))
    private Money totalCost;

    @Column(length = FISCAL_INVOICE_MAX)
    private String fiscalInvoice;

    private Instant paidAt;

    protected PurchaseOrder() {
    }

//    private PurchaseOrder() {
//
//    }
//
//    public void place(Instant plaidAt) {
//        if (totalPieces() < )
//    }
}
