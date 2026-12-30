package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import dev.arcanus.api_store.modules.store.value_objects.OrderItemStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

import static dev.arcanus.api_store.modules.store.entities.ColorOption.COLOR_LABEL_MAX;
import static dev.arcanus.api_store.modules.store.entities.SizeOption.SIZE_LABEL_MAX;

@Entity
@Table(name = "customer_orders_items")
public class CustomerOrderItem extends BaseEntity {

    private static final int QUANTITY_MAX = 99;
    private static final int NOTES_MAX = 60;
    private static final int PRODUCT_CODE_MAX = 20;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private CustomerOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_item_id", nullable = false)
    private CatalogItem catalogItem;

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

    protected CustomerOrderItem() {
    }

    static CustomerOrderItem draft(
            CustomerOrder order, CatalogItem catalogItem,
            int quantity, ColorOption colorOption, SizeOption sizeOption, String notes,
            User createdBy, LocalDate today
    ) {
        Objects.requireNonNull(catalogItem, "O item do catálogo a que pertence a ordem é obrigatório");
        if (!catalogItem.getCatalog().isOpenFor(today)) {
            throw new BusinessStoreException("O catálogo não está aberto para pedidos");
        }
        Product product = catalogItem.getProduct();

        var item = new CustomerOrderItem();
        item.order = Objects.requireNonNull(order, "O pedido do cliente é obrigatório");
        item.catalogItem = catalogItem;
        item.createdBy = Objects.requireNonNull(createdBy, "O usuário que criou lançou o pedido é obrigatório");
        item.productCode = product.getCode();
        item.colorOption = colorOption;
        item.color = colorOption.getLabel();
        item.sizeOption = sizeOption;
        item.size = sizeOption.getLabel();
        item.notes = TextNormalizer.requiredText(notes, "Observação", NOTES_MAX);
        item.snapshotPrice();
        item.changeQuantity(quantity);
        return item;
    }


    // ---------- consultas ----------
    public boolean matches(CatalogItem catalogItem, ColorOption colorOption, SizeOption sizeOption) {
        return Objects.equals(this.catalogItem.getProduct(), catalogItem.getProduct())
                && Objects.equals(this.colorOption, colorOption)
                && Objects.equals(this.sizeOption, sizeOption)
                ;
    }

    public Money profit() {
        return getTotalPrice().subtract(unitCost.multiply(quantity));
    }

    public boolean isOpen() {
        return !status.isTerminal()
                && status != OrderItemStatus.DELIVERED;
    }

    // ---------- Mundanças permitidas enquanto a ordem estiver em rascunho ----------

    void changeQuantity(int quantity) {
        requireDraft("alterar a quantidade");
        if (quantity < 1 || quantity > QUANTITY_MAX) {
            throw new BusinessStoreException("A quantidade deve estar entre 1 e " + QUANTITY_MAX);
        }
        Money newGrossTotal = unitPrice.multiply(quantity);
        if (discount.isGreaterThan(newGrossTotal)) {
            throw new BusinessStoreException("A quantidade não pode ser reduzida porque o desconto aplicado supera o novo total. Reduza o desconto");
        }
        this.quantity = quantity;
        recalculateTotal();
    }

    void changeVariant(ColorOption colorOption, SizeOption sizeOption) {
        requireDraft("alterar cor/tamanho");
        catalogItem.getProduct().requireOffers(colorOption, sizeOption);
        this.colorOption = Objects.requireNonNull(colorOption);
        this.sizeOption = Objects.requireNonNull(sizeOption);
        this.color = colorOption.getLabel();
        this.size = sizeOption.getLabel();
    }

    void applyDiscount(Money discount) {
        requireDraft("aplicar desconto");
        if (discount == null || discount.isNegative() || discount.isGreaterThan(grossTotal())) {
            throw new BusinessStoreException("Desconto inválido para este item");
        }

        this.discount = discount;
        recalculateTotal();
    }

    void reprice() {
        requireDraft("recalcular o preço");
        snapshotPrice();
        if (discount.isGreaterThan(grossTotal())) {
            this.discount = grossTotal();
        }
        recalculateTotal();
    }

    // ---------- Transições de status ----------

    void confirm(Instant now) {
        transitionTo(OrderItemStatus.CONFIRMED);
        this.confirmedAt = Objects.requireNonNull(now, "a data de confirmação é obrigatória");
    }

    void markOrdered(Instant now) {
        transitionTo(OrderItemStatus.ORDERED);
        this.orderAt = Objects.requireNonNull(now, "a data do pedido é obrigatória");
    }

    void markShipped() {
        transitionTo(OrderItemStatus.SHIPPED);
    }

    void markReceived() {
        transitionTo(OrderItemStatus.RECEIVED);
    }

    void markReadyToDelivery() {
        transitionTo(OrderItemStatus.READY_TO_DELIVERY);
    }

    void deliver(Instant now) {
        transitionTo(OrderItemStatus.DELIVERED);
        this.deliveredAt = Objects.requireNonNull(now, "a data de entrega é obrigatória");
    }

    void cancel() {
        transitionTo(OrderItemStatus.CANCELLED);
    }

    void returnItem() {
        transitionTo(OrderItemStatus.RETURNED);
    }

    void promiseFor(Instant promisedAt) {
        if (status.isTerminal()) throw new BusinessStoreException("Item já finalizado");
        this.promisedAt = promisedAt;
    }

    // ---------- cálculo de frete ----------
    void assignFreightShare(Money share) {
        if (status != OrderItemStatus.ORDERED && status != OrderItemStatus.SHIPPED) {
            throw new BusinessStoreException("O frete só pode definido com o item solicitado ou enviado pelo fabricante");
        }
        if (share == null || share.isNegative()) {
            throw new BusinessStoreException("Valor de frete inválido");
        }
        this.freightShare = share;
    }

    public Money payableTotal() {
        return totalPrice.add(freightShare);
    }


    // ---------- métodos internos ----------

    private void requireDraft(String action) {
        if (status != OrderItemStatus.DRAFT) {
            throw new BusinessStoreException("Só é possível " + action + " enquanto o item estiver em rascnho.");
        }
    }

    private Money grossTotal() {
        return unitPrice.multiply(quantity);
    }

    private void recalculateTotal() {
        this.totalPrice = grossTotal().subtract(discount);
    }

    private void snapshotPrice() {
        if (!catalogItem.hasCost()) {
            throw new BusinessStoreException("O produto não possui custo definido para compor o pedido");
        }
        this.unitCost = catalogItem.getOriginalCost(); //Preço original
        this.commissionPercent = catalogItem.getCommissionPercent();
        this.unitPrice = catalogItem.unitPrice(); //Preço para cliente: Preço original - desconto do fabricante + comissão da loja
    }

    private void transitionTo(OrderItemStatus next) {
        if (!status.canTransitionTo(next)) {
            throw new BusinessStoreException("O item não pode mudar o status de: " + status + " -> " + next);
        }
        this.status = next;
    }

    // ---------- getters ----------

    public String getProductCode() {
        return this.productCode;
    }

    public Product getProduct() {
        return this.catalogItem.getProduct();
    }

    public CatalogItem getCatalogItem() {
        return this.catalogItem;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public ColorOption getColorOption() {
        return this.colorOption;
    }

    public String getColor() {
        return this.color;
    }

    public SizeOption getSizeOption() {
        return this.sizeOption;
    }

    public String getSize() {
        return this.size;
    }

    public String getNotes() {
        return this.notes;
    }

    public Money getUnitCost() {
        return this.unitCost;
    }

    public Money getUnitPrice() {
        return this.unitPrice;
    }

    public Money getDiscount() {
        return this.discount;
    }

    public Money getTotalPrice() {
        return this.totalPrice;
    }

    public BigDecimal getCommissionPercent() {
        return this.commissionPercent;
    }

    public String getOrderItemStatus() {
        return this.status.toString();
    }

    public OrderItemStatus getStatus() {
        return this.status;
    }

    public Money getFreightShare() {
        return this.freightShare;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public Instant getPromisedAt() {
        return promisedAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public Instant getOrderAt() {
        return orderAt;
    }


}
