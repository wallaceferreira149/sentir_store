package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "inbound_shipments")
public class InboundShipment extends BaseEntity {

    private static final int CARRIER_MAX = 80;
    private static final int TRACKING_CODE_MAX = 60;
    private static final int NOTE_MAX = 60;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "purchase_order_id", nullable = false, unique = true)
    private PurchaseOrder purchaseOrder;

    @Column(length = CARRIER_MAX)
    private String carrier; //nome da transportadora (correios, jadlog)

    @Column(length = TRACKING_CODE_MAX)
    private String trackingCode;

    @Embedded
    private Money freightCost;

    private Instant shippedAt;

    private Instant recievedAt;

    @Column(length = NOTE_MAX)
    private String notes;

    protected InboundShipment() {}

    public InboundShipment(PurchaseOrder purchaseOrder, String carrier, String trackingCode, BigDecimal freightCost) {
        this.purchaseOrder = Objects.requireNonNull(purchaseOrder);
        changeCarrier(carrier);
        changeTrackingCode(trackingCode);
        changeFreightCost(freightCost);
    }

    public void changeCarrier(String carrier) {
        this.carrier = TextNormalizer.requiredText(carrier, "Nome do transportador", CARRIER_MAX);
    }

    public void changeTrackingCode(String trackingCode) {
        this.trackingCode = TextNormalizer.optionalText(trackingCode, "O código de rastreio", TRACKING_CODE_MAX);
    }

    public void changeFreightCost(BigDecimal freightCost) {
        this.freightCost = Money.of(freightCost);
    }

    public void changeShippedAt(Instant shippedAt) {
        this.shippedAt = shippedAt;
    }

    public void changeRecievedAt(Instant recievedAt) {
        this.recievedAt = recievedAt;
    }

    public String getCarrier() { return this.carrier; }
    public String getTrackingCode() { return this.trackingCode; }
    public Money getFreightCost() { return this.freightCost; }
    public String getFreightCostFormatted() { return this.freightCost.toString(); }
}
