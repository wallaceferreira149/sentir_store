package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.modules.store.value_objects.Address;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "customer_address")
public class CustomerAddress extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false)
    private Customer customer;

    @Embedded
    private Address address;

    @Column(name = "is_default", nullable = false)
    private boolean defaultAddress;

    protected CustomerAddress() {
    }

    public CustomerAddress(Customer customer, Address address, boolean defaultAddress) {
        this.customer = Objects.requireNonNull(customer, "Cliente é obrigatório");
        this.address = Objects.requireNonNull(address, "Endereço é obrigatório");
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public Address getAddress() {
        return this.address;
    }

    public boolean isDefaultAddress() {
        return this.defaultAddress;
    }

    public void changeAddress(Address newAddress) {
        this.address = Objects.requireNonNull(newAddress, "Endereço é obrigatório");
    }

    public void markAsDefault() {
        this.defaultAddress = true;
    }

    public void markAsNotDefault() {
        this.defaultAddress = false;
    }

    public boolean belongsTo(Customer other) {
        return customer.equals(other);
    }

}
