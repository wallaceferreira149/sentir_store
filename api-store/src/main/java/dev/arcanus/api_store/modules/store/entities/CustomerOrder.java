package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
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
    public static final String CODE_PREFIX = "PED-";

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_id", nullable = false, updatable = false)
    private Catalog catalog;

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

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerOrderItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<CustomerOrderPayment> payments = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.NOT_DUE;

    protected CustomerOrder() {
    }

    // ---------- criação ----------

    public static CustomerOrder open(
            Store store, Catalog catalog, Customer customer,
            CustomerOrderChannel channel, String notes, User createdBy, Instant now, LocalDate today
    ) {
        Objects.requireNonNull(store, "A loja é obrigatória.");
        Objects.requireNonNull(customer, "O cliente é obrigatório");
        if (!customer.belongsTo(store)) {
            throw new BusinessStoreException("O cliente não pertence a essa loja");
        }
        if (catalog == null || !catalog.belongsTo(store) || !catalog.isOpenFor(today)) {
            throw new BusinessStoreException("Catálogo indisponível para pedidos");
        }
        var order = new CustomerOrder();
        order.store = store;
        order.catalog = catalog;
        order.customer = customer;
        order.code = CODE_PREFIX + String.format("%05d", store.nextOrderNumber());
        order.channel = channel;
        order.orderAt = Objects.requireNonNull(now);
        order.notes = TextNormalizer.optionalText(notes, "Observações", NOTES_MAX);
        order.createdBy = Objects.requireNonNull(createdBy, "Usuário que registra o pedido do cliente é obrigatório");
        return order;
    }

    // ---------- Escolha de itens pelo cliente ----------

    private static Money sum(List<CustomerOrderItem> items, Function<CustomerOrderItem, Money> f) {
        return items.stream().map(f).reduce(Money.zero(), Money::add);
    }

    // ---------- Comportamento ----------

    public CustomerOrderItem addItem(
            CatalogItem catalogItem, int quantity, ColorOption colorOption, SizeOption sizeOption,
            String notes, User createdBy, LocalDate today
    ) {
        Objects.requireNonNull(catalogItem, "O produto do catalogo é obrigatório");
        Product product = catalogItem.getProduct();

        if (!product.belongsTo(store)) {
            throw new BusinessStoreException("O produto não pertence a esta loja");
        }
        if (!product.isActive()) {
            throw new BusinessStoreException("O produto não está ativo");
        }
        if (quantity < 1) {
            throw new BusinessStoreException("A quantidade de produtos deve ser maior que zero");
        }

        if (!catalogItem.getCatalog().equals(catalog)) {
            throw new BusinessStoreException("O produto não pertence a este catalogo");
        }

        product.requireOffers(colorOption, sizeOption);

        var existing = items.stream()
                .filter(
                        item -> item.getStatus() == OrderItemStatus.DRAFT && item.matches(catalogItem, colorOption, sizeOption))
                .findFirst();
        if (existing.isPresent()) {
            var item = existing.get();
            item.changeQuantity(item.getQuantity() + quantity);
            return item;
        }

        var item = CustomerOrderItem.draft(this, catalogItem, quantity, colorOption, sizeOption, notes, createdBy, today);
        items.add(item);
        return item;
    }

    public void changeItemQuantity(CustomerOrderItem item, int quantity) {
        requiredOwned(item);
        item.changeQuantity(quantity);
    }

    public void changeItemVariant(CustomerOrderItem item, ColorOption colorOption, SizeOption sizeOption) {
        requiredOwned(item);
        item.changeVariant(colorOption, sizeOption);
    }

    public void applyItemDiscount(CustomerOrderItem item, Money discount) {
        requiredOwned(item);
        item.applyDiscount(discount);
    }

    public void repriceItem(CustomerOrderItem item) {
        requiredOwned(item);
        item.reprice();
    }

    // ---------- Fluxo do pedido ----------

    public void removeDraftItem(CustomerOrderItem item) {
        requiredOwned(item);
        if (item.getStatus() != OrderItemStatus.DRAFT) {
            throw new BusinessStoreException("Só é possível remover itens em rascunho");
        }
        items.remove(item);
    }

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

    public void markItemReadyToDelivery(CustomerOrderItem item) {
        change(item, CustomerOrderItem::markReadyToDelivery);
    }

    public void markItemReceived(CustomerOrderItem item) {
        change(item, CustomerOrderItem::markReceived);
    }

    public void deliverItem(CustomerOrderItem item, Instant now) {
        requiredOwned(item);
        if (item.getStatus() != OrderItemStatus.READY_TO_DELIVERY) {
            throw new BusinessStoreException("O item precisa estar pronto entrega ao cliente");
        }
        if (!isSettled()) {
            throw new BusinessStoreException("A cliente possui saldo em aberto de: " + outstandingBalance());
        }

        item.deliver(now);
        refreshPaymentStatus();
    }

    public void cancelItem(CustomerOrderItem item) {
        change(item, CustomerOrderItem::cancel);
    }

    public void returnItem(CustomerOrderItem item) {
        change(item, CustomerOrderItem::returnItem);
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
        if (isCancelled()) {
            throw new BusinessStoreException("Não é possível registrar pagamento em um pedido cancelado");
        }
        var payment = CustomerOrderPayment.of(this, amount, method, paidAt, note, createdBy);
        payments.add(payment);
        refreshPaymentStatus();
        return payment;
    }

    // ---------- valores ----------

    // a ordem dos if importa para a definição do status
    private void refreshPaymentStatus() {
        var due = amountDue();
        var paid = amountPaid();

        if (due.isZero() && paid.isZero()) {
            paymentStatus = PaymentStatus.NOT_DUE; //O cliente não deve nada pois não existe valor cobrado ou pago
        } else if (!due.isGreaterThan(paid)) {
            paymentStatus = PaymentStatus.SETTLED; // cliente pagou mais que devia, assim sua conta está paga
        } else if (paid.isZero()) {
            paymentStatus = PaymentStatus.PENDING; // cliente está devendo e não pagou
        } else {
            paymentStatus = PaymentStatus.PARTIAL;
        }

    }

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
        var sold = activeItems().stream()
                .filter(item -> item.getStatus() != OrderItemStatus.DRAFT && item.getStatus() != OrderItemStatus.RETURNED)
                .toList();
        return sum(sold, CustomerOrderItem::profit);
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

    public Money overpaidAmount() {
        return amountPaid().subtractOrZero(amountDue());
    }

    public Money outstandingBalance() {
        return amountDue().subtractOrZero(amountPaid());
    }

    // ---------- situação derivada, status está no item e não no pedido ----------

    public boolean isSettled() {
        return !outstandingBalance().isGreaterThan(Money.zero());
    }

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

    public Instant nextPromisedAt() {
        return items.stream()
                .filter(CustomerOrderItem::isOpen)
                .map(CustomerOrderItem::getPromisedAt)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }


    // ---------- métodos internos ----------

    public boolean belongsTo(Store store) {
        return this.store.equals(store);
    }

    private List<CustomerOrderItem> activeItems() {
        return items.stream().filter(item -> item.getStatus() != OrderItemStatus.CANCELLED).toList();
    }

    private void requiredOwned(CustomerOrderItem item) {
        if (item == null) {
            throw new BusinessStoreException("O item não pertence a este pedido");
        }
        boolean owned = items.stream().anyMatch(i ->
                i == item
                        || (i.getId() != null && i.getId().equals(item.getId()))
        );
        if (!owned) {
            throw new BusinessStoreException("O item não pertence a este pedido");
        }
    }

    // getters (coleções somente leitura), sem setters
    public List<CustomerOrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<CustomerOrderPayment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public Store getStore() {
        return store;
    }

    public Catalog getCatalog() {return catalog;}

    public Manufacturer getManufacturer() { return catalog.getManufacturer(); }

    public Customer getCustomer() {
        return customer;
    }

    public String getCode() {
        return code;
    }

    public CustomerOrderChannel getChannel() {
        return channel;
    }

    public Instant getOrderAt() {
        return orderAt;
    }

    public String getNotes() {
        return notes;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
