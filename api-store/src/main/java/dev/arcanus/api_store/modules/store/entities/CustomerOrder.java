package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "customer-orders")
public class CustomerOrder extends BaseEntity {

    private String orderNumber;

    //preparar entidade para que os status possam ser escolhidos pelo admin
    private CustomerOrderStatus status;

    private CustomerOrderType type;

    private CustomerOrderChannel channel;

    private Instant orderAt;

    private Instant confirmedAt;

    private Instant promisedAt;

    private Instant deliveredAt;

    private String notes;

    //criar a ponta reversa em garment
    @OneToMany(fetch = FetchType.EAGER)
    private Garment garment;

    private int garmentQuantity;


    private Instant createdAt;

    private User createdBy;

    private BigDecimal
    ;






    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;


}
