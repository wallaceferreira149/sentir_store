package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.PhoneConverter;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Email;
import dev.arcanus.api_store.modules.store.value_objects.Phone;
import dev.arcanus.api_store.modules.store.value_objects.PixKey;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    public static final int MAX_RECENT_CHOICES = 30;
    private static final int MAX_NAME = 160;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false, length = 160)
    private String name;

    @Embedded
    private Email email;

    @Convert(converter = PhoneConverter.class)
    @Column(nullable = false, length = 20)
    private Phone phone;

    @Column(nullable = false, length = 255)
    private String accessCode;

    @Column(name = "pix_key", length = 77)
    private String pixKey;

    @OneToMany(
            mappedBy = "customer",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<CustomerAddress> addresses = new ArrayList<>();

//    @Column(name = "consentimento_em", nullable = false)
//    private Instant consentimentoEm;
//
//    @Column(name = "consentimento_texto", nullable = false, length = 500)
//    private String consentimentoTexto;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

//    //TODO: Me explique porque essas anotações estão sendo utilizadas, em referência normal elas não seriam utilizadas
//    @ElementCollection(fetch = FetchType.LAZY)
//    @CollectionTable(
//            name = "customer_recent_choices",
//            joinColumns = @JoinColumn(name = "customer_id"))
//    @OrderBy("chosenAt DESC")
//    private List<ChoiceRecord> recentChoices = new ArrayList<>();

    protected Customer() {
    }

    public Customer(Store store, String name, String phone, String pixKey) {
        this.store = Objects.requireNonNull(store, "A loja é obrigatória");
        rename(name);
        changePhone(phone);
        changePixKey(pixKey);
        generateAccessCode();
    }

    public Store getClientStore() {
        return this.store;
    }

    public String getName() {
        return this.name;
    }

    public String getEmail() {
        return this.email.toString();
    }

    public String getPhone() {
        return this.phone.formatted();
    }

    public String getAccessCode() {
        return this.accessCode;
    }

    public String getPixKey() {
        return this.pixKey;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setClientInStore(Store store) {
        this.store = store;
    }

    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome", MAX_NAME);
    }

    public void changeEmail(String email) {
        this.email = Email.of(email);
    }

    public void changePhone(String phone) {
        this.phone = Phone.of(phone);
    }

    public void changePixKey(String pixKey) {
        this.pixKey = PixKey.normalizeOrNull(pixKey);
    }

    public void generateAccessCode() {
        this.accessCode = UUID.randomUUID().toString();
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void addAddress(CustomerAddress newAddress) {
        Objects.requireNonNull(newAddress, "O novo endereço é obrigatório");
        if (addresses.contains(newAddress)) {
            return;
        }
        this.addresses.add(newAddress);
    }

    public void removeAddress(CustomerAddress address) {
        Objects.requireNonNull(address, "O novo endereço é obrigatório");
        if (!this.addresses.remove(address)) {
            throw new BusinessStoreException("Endereço não encontrado para esse cliente");
        }
    }

    public void setDefaultAddress(CustomerAddress seletedAddress) {
        Objects.requireNonNull(seletedAddress, "O novo endereço é obrigatório");
        if (!addresses.contains(seletedAddress)) {
            throw new BusinessStoreException("O endereço selecionado não pertence a este cliente");
        }
        addresses.forEach(CustomerAddress::markAsNotDefault);
        seletedAddress.markAsDefault();
    }

//    public void registerChoice(Product product) {
//        registerChoice(product, Instant.now());
//    }
//
//    public void registerChoice(Product product, Instant chosenAt) {
//        Objects.requireNonNull(product, "A peça é obrigatória");
//        if (!product.belongsTo(this.store)) {
//            throw new BusinessStoreException("A peça não pertence à loja desse cliente");
//        }
//        recentChoices.add(ChoiceRecord.from(product, chosenAt));
//        trimHisyory();
//    }

//    public PreferenceProfile preferenceProfile() {
//        return PreferenceProfile.from(recentChoices);
//    }

//    public List<String> preferredSize(int limit) {
//        return preferenceProfile().favoriteColors(limit);
//    }
//
//    public int affinityFor(Product product) {
//        return preferenceProfile().affinityFor(product);
//    }
//
//    private void trimHisyory() {
//        while (recentChoices.size() > MAX_RECENT_CHOICES) {
//            recentChoices.stream()
//                    .min(Comparator.comparing(ChoiceRecord::getChosenAt))
//                    .ifPresent(recentChoices::remove);
//        }
//    }

    public boolean belongsTo(Store store) {
        return this.store.equals(store);
    }


//    public Instant getConsentimentoEm() {
//        return consentimentoEm;
//    }
//
//    public void setConsentimentoEm(Instant consentimentoEm) {
//        this.consentimentoEm = consentimentoEm;
//    }
//
//    public String getConsentimentoTexto() {
//        return consentimentoTexto;
//    }
//
//    public void setConsentimentoTexto(String consentimentoTexto) {
//        this.consentimentoTexto = consentimentoTexto;
//    }

}
