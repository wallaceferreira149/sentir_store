package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "inbound_shipments")
public class InboundShipment extends BaseEntity {

    private PurchaseOrder purchaseOrder;

    private
}
