package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.value_objects.CustomerOrderChannel;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import dev.arcanus.api_store.modules.store.value_objects.OrderItemStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.awt.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

import static dev.arcanus.api_store.modules.store.entities.ColorOption.COLOR_LABEL_MAX;
import static dev.arcanus.api_store.modules.store.entities.SizeOption.SIZE_LABEL_MAX;

@Entity
@Table(name = "customer_orders_items")
public class CustomerOrderItem extends BaseEntity {

    private static final int QUANTITY_MAX = 99;
    private static final int COLOR_MAX = 60;
    private static final int SIZE_MAX = 20;
    private static final int NOTES_MAX = 60;
    private static final int PRODUCT_CODE_MAX = 20;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // ---------- Snapshot do produto no momento do pedido (caso mude no futuro) ----------

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "unit_cost_cents", nullable = false))
    private Money unitCost;

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "unit_price_cents", nullable = false))
    private Money unitPrice;

    @Column(length = PRODUCT_CODE_MAX, nullable = false)
    private String productCode;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "color_option_id", nullable = false)
    private ColorOption colorOption;

    @Column(nullable = false, length = COLOR_LABEL_MAX)
    private String color;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "size_option_id", nullable = false)
    private SizeOption sizeOption;

    @Column(nullable = false, length = SIZE_LABEL_MAX)
    private String size;

    @Column(nullable = false)
    private int quantity;

    // ---------- Valores ----------

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "discount_cents", nullable = false))
    private Money discount = Money.zero();

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "total_price_cents", nullable = false))
    private Money totalPrice;

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "freight_share_cents", nullable = false))
    private Money freightShare = Money.zero();

    // ---------- Ciclo de vida ----------

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderItemStatus status = OrderItemStatus.DRAFT;     //preparar entidade para que os status possam ser escolhidos pelo admin

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant orderAt;

    private Instant confirmedAt;

    private Instant promisedAt;

    private Instant deliveredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    // ---------- Metadados ----------

    @Column(length = NOTES_MAX)
    private String notes;

    // ---------- Criação ----------

    protected CustomerOrderItem() {}

    public static CustomerOrderItem draft(
            CustomerOrder order, Product product,
            int quantity, ColorOption colorOption, SizeOption sizeOption, String notes,
            User createdBy
    ) {
        var item = new CustomerOrderItem();
        item.order = Objects.requireNonNull(order, "O pedido do cliente é obrigatório");
        item.product = Objects.requireNonNull(product, "O produto solicitado é obrigatório");
        item.createdBy = createdBy;
        item.productCode = product.getCode();
        item.colorOption = colorOption;
        item.color = colorOption.getLabel();
        item.sizeOption = sizeOption;
        item.size = sizeOption.getLabel();
        item.notes = notes == null ? null : limited(notes, NOTES_MAX, "observação");
        item.snapshotPriceFrom(product);
        item.changeQuantity(quantity);
        return item;
    }



    // ---------- consultas ----------
    public boolean matches(Product product, ColorOption colorOption, SizeOption sizeOption) {
        return Objects.equals(this.product, product)
                && Objects.equals(this.colorOption, colorOption)
                && Objects.equals(this.sizeOption, sizeOption)
        ;
    }

    public Money profit() {
        return getTotalPrice().subtract(unitCost.multiply(quantity));
    }

    // ---------- Mundanças permitidas enquanto a ordem estiver em rascunho ----------

    public void changeQuantity(int quantity) {
        requireDraft("alterar a quantidade");
        if (quantity < 1 || quantity > QUANTITY_MAX) {
            throw new BusinessStoreException("A quantidade deve estar entre 1 e " + QUANTITY_MAX);
        }
        this.quantity = quantity;
        recalculateTotal();
    }

    public void changeVariant(ColorOption colorOption, SizeOption sizeOption) {
        requireDraft("alterar cor/tamanho");
        product.requireOffers(colorOption, sizeOption);
        this.colorOption = Objects.requireNonNull(colorOption);
        this.sizeOption = Objects.requireNonNull(sizeOption);
        this.color = colorOption.getLabel();
        this.size = sizeOption.getLabel();
    }

    // ---------- Transições de status ----------

    void confirm(Instant now) {
        transitionTo(OrderItemStatus.CONFIRMED);
        this.confirmedAt = now;
    }

    void markOrdered(Instant now) {
        transitionTo(OrderItemStatus.ORDERED);
        this.orderAt = now;
    }
    void markShipped() { transitionTo(OrderItemStatus.SHIPPED);}
    void markReceived() { transitionTo(OrderItemStatus.RECEIVED);}

    void deliver(Instant now) {
        transitionTo(OrderItemStatus.DELIVERED);
        this.deliveredAt = now;
    }

    void cancel() { transitionTo(OrderItemStatus.CANCELLED);}

    void promiseFor(Instant promisedAt) {
        if (status.isTerminal()) throw new BusinessStoreException("Item já finalizado");
        this.promisedAt = promisedAt;
    }

    // ---------- calculos ----------
    public void assignFreightShare(Money share) {
        if (status != OrderItemStatus.ORDERED && status != OrderItemStatus.SHIPPED) {
            throw new BusinessStoreException("O frete só pode definido com o item solicitado ou enviado pelo fabricante");
        }
        if (share == null || share.isNegative()) {
            throw new BusinessStoreException("Valor de frete inválido");
        }
        this.freightShare = share;
    }

    public Money payableTotal() { return totalPrice.add(freightShare); }

    public void applyDiscount(Money discount) {
        requireDraft("aplicar desconto");
        if (discount.isNegative() || discount.isGraterThan(grossTotal())) {
            throw new BusinessStoreException("Desconto inválido para este item");
        }

        this.discount = discount;
        recalculateTotal();
    }

    public void reprice() {
        requireDraft("recalcular o preço");
        snapshotPriceFrom(product);
        recalculateTotal();
    }


    // ---------- métodos auxiliares ----------

    private void requireDraft(String action) {
        if (status != OrderItemStatus.DRAFT) {
            throw new BusinessStoreException("Só é possível " + action + " enquanto o item estiver em rascnho.");
        }
    }

    private Money grossTotal(){
        return unitPrice.multiply(quantity);
    }

    //TODO: Reduzir a quantidade pode deixar o desconto maior que o total
    private void recalculateTotal() {
        this.totalPrice = grossTotal().subtract(discount);
    }

    private static String limited(String value, int max, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessStoreException("Informe " + field);
        }

        var v = value.strip();
        if (v.length() > max) throw new BusinessStoreException(field + " excede " + max + " caracteres");

        return v;
    }

    private void snapshotPriceFrom(Product product) {
        this.unitCost = product.getCost();
        this.commissionPercent = product.getComissionPercent();
        this.unitPrice = unitCost.add(unitCost.percentage(commissionPercent));
    }

    private void transitionTo(OrderItemStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new BusinessStoreException("O item não pode mudar o status de: " + status + " -> " + next);
        }
        this.status = next;
    }

    // ---------- getters ----------

    public String getProductCode() { return this.productCode; }
    public Product getProduct() { return this.product; }
    public int getQuantity() { return this.quantity; }
    public ColorOption getColorOption() { return this.colorOption; }
    public String getColor() { return this.color; }
    public SizeOption getSizeOption() { return this.sizeOption; }
    public String getSize() { return this.size; }
    public String getNotes() { return this.notes; }
    public Money getUnitCost() { return this.unitCost; }
    public Money getUnitPrice() { return this.unitPrice; }
    public Money getDiscount() { return this.discount; }
    public Money getTotalPrice() { return this.totalPrice; }
    public BigDecimal getCommissionPercent() { return this.commissionPercent; }
    public String getOrderItemStatus() { return this.status.toString(); }
    public OrderItemStatus getStatus() { return this.status; }
    public Money getFreightShare() { return this.freightShare; }
    public Instant getConfirmedAt() { return confirmedAt; }
    public Instant getPromisedAt()  { return promisedAt; }
    public Instant getDeliveredAt() { return deliveredAt; }

}
