package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import dev.arcanus.api_store.modules.store.value_objects.PaymentMethod;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "customer_order_payments")
public class CustomerOrderPayment extends BaseEntity {

    public static final int NOTE_MAX = 120;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private CustomerOrder order;

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "amount_cents", nullable = false))
    private Money amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    @Column(nullable = false)
    private Instant paidAt;

    @Column(length = NOTE_MAX)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registered_by_id")
    private User registeredBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected CustomerOrderPayment() {
    }

    static CustomerOrderPayment of(CustomerOrder order, Money amount, PaymentMethod method, Instant paidAt, String note, User registeredBy) {
        if (amount == null || amount.isNegative() || amount.isZero()) {
            throw new BusinessStoreException("O valor do pagamento deve ser maior que zero");
        }
        var payment = new CustomerOrderPayment();
        payment.order = Objects.requireNonNull(order, "O pedido é obrigatório");
        payment.amount = amount;
        payment.method = Objects.requireNonNull(method, "A forma de pagamento é obrigatória");
        payment.paidAt = Objects.requireNonNull(paidAt);
        payment.note = TextNormalizer.optionalText(note, "Observação", NOTE_MAX);
        payment.registeredBy = Objects.requireNonNull(registeredBy, "Usuário que resgistra o pagamento é obrigatório");
        return payment;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return method;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public String getNote() {
        return note;
    }

    public User getRegisteredBy() {
        return registeredBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public CustomerOrder getOrder() {
        return order;
    }
}
