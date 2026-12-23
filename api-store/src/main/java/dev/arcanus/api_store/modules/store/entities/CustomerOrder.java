package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.*;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

@Entity
@Table(name = "customer_orders",
    uniqueConstraints = @UniqueConstraint(
            name = "uk_customer_order_store_code",
            columnNames = {"store_id", "code"}
    )
)
public class CustomerOrder extends BaseEntity {

    public static final int CODE_MAX = 20;
    public static final int NOTES_MAX = 120;
    public static final String CODE_PREFFIX = "PED-";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    //será que cascate all é uma boa ideia?
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false)
    private Customer customer;

    @Column(nullable = false, length = CODE_MAX)
    private String code;

    @Enumerated(EnumType.STRING)
    private CustomerOrderChannel channel;

    @Column(nullable = false, updatable = false)
    private Instant orderAt;

    @Column(length = NOTES_MAX)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User createdBy;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerOrderItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<CustomerOrderPayment> payments = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.NOT_DUE;

    protected CustomerOrder() {}

    // ---------- criação ----------

    public static CustomerOrder open(
            Store store, Customer customer, String code,
            CustomerOrderChannel channel, String notes, User createdBy, Instant now
    ) {
        Objects.requireNonNull(store, "A loja é obrigatória.");
        Objects.requireNonNull(customer, "O cliente é obrigatório");
        if (!customer.belongsTo(store)) {
            throw new BusinessStoreException("O cliente não pertence a essa loja");
        }
        var order = new CustomerOrder();
        order.store = store;
        order.customer = customer;
        order.code = CODE_PREFFIX + String.format("%05d", store.nextOrderNumber());
        order.channel = channel;
        order.orderAt = Objects.requireNonNull(now);
        order.notes = TextNormalizer.optionalText(notes, "Observações", NOTES_MAX);
        order.createdBy = createdBy;
        return order;
    }

    // ---------- Escolha de itens pelo cliente ----------

    public CustomerOrderItem addItem(
            Product product, int quantity, ColorOption colorOption, SizeOption sizeOption,
            String notes, User createdBy
    ) {
        Objects.requireNonNull(product, "O produto é obrigatório");
        if (!product.belongsTo(store)) {
            throw new BusinessStoreException("O produto não pertence a esta loja");
        }
        if (!product.isActive()) {
            throw new BusinessStoreException("O produto não está ativo");
        }

        product.requireOffers(colorOption, sizeOption);

        var existing = items.stream()
                .filter(
                        item -> item.getStatus() == OrderItemStatus.DRAFT && item.matches(product, colorOption, sizeOption))
                .findFirst();
        if (existing.isPresent()) {
            var item = existing.get();
            item.changeQuantity(item.getQuantity() + quantity);
            return item;
        }

        var item = CustomerOrderItem.draft(this, product, quantity, colorOption, sizeOption, notes, createdBy);
        items.add(item);
        return item;
    }

    public void removeDraftItem(CustomerOrderItem item) {
        requiredOwned(item);
        if (item.getStatus() != OrderItemStatus.DRAFT) {
            throw new BusinessStoreException("Só é possível remover itens em rascunho");
        }
        items.remove(item);
    }

    // ---------- Fluxo do pedido ----------

    // cliente autoriza todos os itens em rascunho: DRAFT -> CONFIRMED
    public void confirmAll(Instant now) {
        var drafts = items.stream().filter(i -> i.getStatus() == OrderItemStatus.DRAFT).toList();
        if (drafts.isEmpty()) {
            throw new BusinessStoreException("Não há itens em rascunho para confirmar");
        }
        drafts.forEach(i -> i.confirm(now));
        refreshPaymentStatus(); // uma única vez, depois de todos
    }

    public void confirmItem(CustomerOrderItem item, Instant now) {
        change(item, i -> i.confirm(now));
    }

    public void markItemOrdered(CustomerOrderItem item, Instant now) {
        change(item, i -> i.markOrdered(now));
    }

    public void markItemShipped(CustomerOrderItem item) {
        change(item, CustomerOrderItem::markShipped);
    }

    public void markItemReceived(CustomerOrderItem item) {
        change(item, CustomerOrderItem::markReceived);
    }

    public void deliverItem(CustomerOrderItem item, Instant now) {
        requiredOwned(item);
        if (item.getStatus() != OrderItemStatus.RECEIVED) {
            throw new BusinessStoreException("O item ainda não chegou à loja");
        }
        if (!isSettled()) {
            throw new BusinessStoreException("A cliente possui saldo em aberto de: " + outstandingBalance());
        }
        item.deliver(now);
    }

    public void cancelItem(CustomerOrderItem item) {
        change(item, CustomerOrderItem::cancel);
    }

    public void assignItemFreight(CustomerOrderItem item, Money share) {
        change(item, i -> i.assignFreightShare(share));
    }

    public void promiseItem(CustomerOrderItem item, Instant promisedAt) {
        change(item, i -> i.promiseFor(promisedAt));
    }

    private void change(CustomerOrderItem item, Consumer<CustomerOrderItem> action) {
        requiredOwned(item);
        action.accept(item);
        refreshPaymentStatus();
    }

    // ---------- Registro manual de pagamento ----------
    public CustomerOrderPayment registerPayment(Money amount, PaymentMethod method,
                                                Instant paidAt, String note, User createdBy) {
        var payment = CustomerOrderPayment.of(this, amount, method, paidAt, note, createdBy);
        payments.add(payment);
        refreshPaymentStatus();
        return payment;
    }

    // a ordem dos if importa para a definição do status
    private void refreshPaymentStatus() {
        var due = amountDue();
        var paid = amountPaid();

        if (due.isZero() && paid.isZero()) {
            paymentStatus = PaymentStatus.NOT_DUE; //O cliente não deve nada pois não existe valor cobrado ou pago
        } else if (!due.isGraterThan(paid)) {
            paymentStatus = PaymentStatus.SETTLED; // cliente pagou mais que devia, assim sua conta está paga
        } else if (paid.isZero()) {
            paymentStatus = PaymentStatus.PENDING; // cliente está devendo e não pagou
        } else {
            paymentStatus = PaymentStatus.PARTIAL;
        }

    }

    // ---------- valores ----------

    public Money totalPrice() {
        return sum(activeItems(), CustomerOrderItem::getTotalPrice);
    }

    public Money totalFreight() {
        return sum(activeItems(), CustomerOrderItem::getFreightShare);
    }

    public Money payableTotal() {
        return totalPrice().add(totalFreight());
    }

    public Money totalProfit() {
        return sum(activeItems(), CustomerOrderItem::profit);
    }

    public int totalQuantity() {
        return activeItems().stream().mapToInt(CustomerOrderItem::getQuantity).sum();
    }

    public Money amountPaid() {
        return payments.stream().map(CustomerOrderPayment::getAmount).reduce(Money.zero(), Money::add);
    }

    public Money amountDue() {
        var billable = activeItems().stream().filter(
                item -> item.getStatus().isBillable()).toList();
        return sum(billable, CustomerOrderItem::payableTotal);
    }

    public Money outstandingBalance() {
        return amountDue().subtract(amountPaid());
    }

    public boolean isSettled() {
        return !outstandingBalance().isGraterThan(Money.zero());
    }

    // ---------- situação derivada, status está no item e não no pedido ----------

    public boolean isEmpty() {
        return items.isEmpty();
    }
    public boolean isCancelled() {
        return !items.isEmpty() && items.stream().allMatch(i -> i.getStatus() == OrderItemStatus.CANCELLED);
    }
    public boolean isFullDelivered() {
        var active = activeItems();
        return !active.isEmpty() && active.stream().allMatch(i -> i.getStatus() == OrderItemStatus.DELIVERED);
    }
    public boolean belongsTo(Store store) {
        return this.store.equals(store);
    }

    // ---------- métodos internos ----------

    private List<CustomerOrderItem> activeItems() {
        return items.stream().filter(item -> item.getStatus() != OrderItemStatus.CANCELLED).toList();
    }

    private void requiredOwned(CustomerOrderItem item) {
        if (item == null || !items.contains(item)) {
            throw new BusinessStoreException("O item não pertence a este pedido");
        }
    }

    private static Money sum(List<CustomerOrderItem> items, Function<CustomerOrderItem, Money> f) {
        return items.stream().map(f).reduce(Money.zero(), Money::add);
    }

    // getters (coleções somente leitura), sem setters
    public List<CustomerOrderItem> getItems()       { return Collections.unmodifiableList(items); }
    public List<CustomerOrderPayment> getPayments() { return Collections.unmodifiableList(payments); }
    public Store getStore() { return store; }
    public Customer getCustomer() { return customer; }
    public String getCode() { return code; }
    public CustomerOrderChannel getChannel() { return channel; }
    public Instant getOrderAt() { return orderAt; }
    public String getNotes() { return notes; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }

}
