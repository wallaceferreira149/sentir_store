package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Phone;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "sales_representatives")
public class SalesRepresentative extends BaseEntity {

    public static final int NAME_MAX = 160;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manufactures_id", nullable = false, updatable = false)
    private Manufacturer manufacturer;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @Column(nullable = false, length = 20)
    private Phone phone;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected SalesRepresentative() {
    }

    public SalesRepresentative(Manufacturer manufacturer, Store store, String name, String phone) {
        this.manufacturer = Objects.requireNonNull(manufacturer, "A fabricante do representante é obrigatória");
        this.store = manufacturer.getStore();
        rename(name);
        changePhone(phone);
    }

    // ---------------- BEHAVIOR -----------
    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do representante comercial", NAME_MAX);
    }

    public void changePhone(String phone) {
        this.phone = Phone.of(phone);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    // --------- QUERIES ------------

    public boolean belongsTo(Store other) {
        return store.equals(other);
    }

    // ----------- GETTERS ----------
    public Store getStore() {
        return store;
    }

    public Manufacturer getManufacturer() {
        return manufacturer;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone.formatted();
    }

    public boolean isActive() {
        return active;
    }


}
