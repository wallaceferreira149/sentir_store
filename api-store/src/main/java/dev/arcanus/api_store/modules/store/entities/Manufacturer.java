package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.PhoneConverter;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Email;
import dev.arcanus.api_store.modules.store.value_objects.Phone;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "manufactures")
public class Manufacturer extends BaseEntity {

    public static final int NAME_MAX = 160;
    public static final int CONTACT_MAX = 160;
    public static final int DEFAULT_MINIMUM_PIECES = 12;
    public static final int EMAIL_MAX = 254;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @Column(nullable = false, length =  NAME_MAX)
    private String name;

    @Column(length =  EMAIL_MAX)
    private Email email;

    @Column(length =  CONTACT_MAX)
    private String contactName;

    @Convert(converter = PhoneConverter.class)
    @Column(length = 20)
    private Phone contactPhone;

    @Column(nullable = false)
    private int defaultMinimumPieces = DEFAULT_MINIMUM_PIECES;

    @Column(nullable = false)
    private boolean active = true;

    protected Manufacturer() {}

    public Manufacturer(Store store, String name) {
        this.store = Objects.requireNonNull(store, "A loja que o fabricante atende é obrigatória");
        rename(name);
    }

    // ---------- BEHAVIOR -----------

    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do fabricante", NAME_MAX);
    }

    public void changeEmail(String email) {
        this.email = Email.of(email);
    }

    public void updateContact(String contactName, String phone ) {
        this.contactName = TextNormalizer.optionalText(contactName, "O nome do contato", CONTACT_MAX);
        this.contactPhone = Phone.ofNullable(phone);
    }

    public void changeMinimumPieces(int defaultMinimumPieces) {
        if (defaultMinimumPieces < 1) {
            throw new BusinessStoreException("O mínimo de peças dever ser pelo menos 1");
        }
        this.defaultMinimumPieces = defaultMinimumPieces;
    }

    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }


    // --------------- READ -----------
    public Store getStore() { return store; }
    public String getName() { return name; }
    public String getEmail() { return email.toString(); }
    public String getContactName() { return contactName; }
    public String getContactPhone() { return contactPhone.formatted(); }
    public int getDefaultMinimumPieces() { return defaultMinimumPieces; }
    public boolean isActive() { return active; }

}
