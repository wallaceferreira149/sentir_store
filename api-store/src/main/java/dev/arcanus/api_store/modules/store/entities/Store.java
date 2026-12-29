package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.PhoneConverter;
import dev.arcanus.api_store.modules.store.utils.SlugGenerator;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.*;
import jakarta.persistence.*;
import org.hibernate.validator.constraints.br.CNPJ;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

import static dev.arcanus.api_store.modules.store.value_objects.PixKey.MAX_LENGTH;

@Entity
@Table(name = "stores")
public class Store extends BaseEntity {

    private static final int STORE_NAME_MAX = 160;
    private static final int SLUG_MAX = 180;
    private static final Duration TRIAL_PERIOD = Duration.ofDays(30);

    @Column(nullable = false, length = STORE_NAME_MAX)
    private String name;

    @Column(nullable = false, length = SLUG_MAX, unique = true)
    private String slug;

    // levar o @cnpj para o DTO
    @CNPJ(format = CNPJ.Format.ALPHANUMERIC, message = "CNPJ inválido")
    @Column(length = 14, unique = true)
    private String cnpj;

    @Embedded
    private Address address;

    @Convert(converter = PhoneConverter.class)
    @Column(length = 20)
    private Phone phone;

    @Embedded
    private Email email;

    @ElementCollection
    @CollectionTable(
            name = "store_pix_keys",
            joinColumns = @JoinColumn(name = "store_id"),
            uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "key_type", "key_value"})
    )
    private Set<PixKey> pixKeys = new HashSet<>();

    @Embedded
    @AttributeOverride(name = "type", column = @Column(name = "default_pix_key_type", length = 10))
    @AttributeOverride(name = "value", column = @Column(name = "default_pix_key", length = MAX_LENGTH))
    private PixKey defaultPixKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SaasAccountStatus accountStatus = SaasAccountStatus.TRIAL;

    private Instant trialEndsAt;

    @Column(nullable = false)
    private long lastOrderNumber;

    protected Store(){}

    public Store(String name, String cnpj, String phone, String email) {
        rename(name);
        changeCnpj(cnpj);
        changePhone(phone);
        changeEmail(email);
        startsTrial();
    }

    // ------------- Comportamento -------------

    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome da loja", STORE_NAME_MAX);
        changeSlug(name);
    }

    private void changeSlug(String value) {
        this.slug = SlugGenerator.from(value);
    }

    public void changeCnpj(String cnpj)
    {
        this.cnpj = TextNormalizer.normalizeRequiredCnpj(cnpj);
    }

    public void changeAddress(Address newAddress) {
        this.address = Objects.requireNonNull(newAddress, "Endereço é obrigatório");
    }

    public void changePhone(String phone) {
        this.phone = Phone.ofNullable(phone);
    }

    public void changeEmail(String email) {
        this.email = Email.of(email);
    }


    // ------------- Comportamento Pix -------------

    public void addPixKey(String input) {
        PixKey key = PixKey.parse(input);
        if (!pixKeys.add(key)) {
            throw new BusinessStoreException("Chave Pix já cadastrada");
        }

        if (defaultPixKey == null) {
            defaultPixKey = key;
        }
    }

    public void removePixKey(String input) {
        PixKey key = PixKey.parse(input);
        if (key.equals(defaultPixKey) && pixKeys.size() > 1) {
            throw new BusinessStoreException("Defina outra chave padrão antes de remover essa chave");
        }
        if (!pixKeys.remove(key)) {
            throw new BusinessStoreException("Chave pix não encontrada");
        }
        if (key.equals(defaultPixKey)) {
            defaultPixKey = null;
        }
    }

    public void changeDefaultPixKey(String input) {
        PixKey key = PixKey.parse(input);
        if (!pixKeys.contains(key)) {
            throw new BusinessStoreException("Chave pix não encontrada");
        }
        defaultPixKey = key;
    }

    // ------------- Comportamento da conta -------------

    public void activate() {
        requiredNotCancelled();
        if (accountStatus == SaasAccountStatus.ACTIVE) {
            throw new BusinessStoreException("A conta já está ativa");
        }
        accountStatus = SaasAccountStatus.ACTIVE;
        trialEndsAt = null;
    }

    public void suspend() {
        requiredNotCancelled();
        if (accountStatus == SaasAccountStatus.SUSPENED) {
            throw new BusinessStoreException("A conta já está suspensa");
        }
        accountStatus = SaasAccountStatus.SUSPENED;
    }
    public void cancel() {
        requiredNotCancelled();
        accountStatus = SaasAccountStatus.CANCELLED;
    }

    // ------------- Consultas -------------
    public String getWhatsappLink() {
        if (this.phone == null) {
            return null;
        }
        return "https://wa.me/" + this.phone.getE164().substring(1);
    }

    //TODO: exige que seja dado lock na store na transação para evitar de ter números repetidos
    public long nextOrderNumber() {
        return ++lastOrderNumber;
    }
    // ------------- internos -------------
    private void startsTrial() {
        accountStatus = SaasAccountStatus.TRIAL;
        trialEndsAt = Instant.now().plus(TRIAL_PERIOD);
    }

    private void requiredNotCancelled() {
        if (accountStatus == SaasAccountStatus.CANCELLED) {
            throw new BusinessStoreException("A conta da loja está cancelada");
        }
    }

    // ------------- getters -------------
    public String getName() { return name; }
    public String getSlug() { return slug; }                                          // NOVO
    public String getCnpj() { return cnpj; }                                          // ALTERADO
    public String getPhone() { return phone == null ? null : phone.formatted(); }
    public Email getEmail() { return email; }                                         // NOVO
    public String getAddress() { return address == null ? null : address.format(); }
    public SaasAccountStatus getAccountStatus() { return accountStatus; }             // NOVO
    public Instant getTrialEndsAt() { return trialEndsAt; }                           // NOVO

    // ALTERADO: quem consulta não consegue modificar a coleção
    public Set<PixKey> getPixKeys() { return Collections.unmodifiableSet(pixKeys); }

    // ALTERADO: a loja pode não ter chave padrão
    public Optional<PixKey> getDefaultPixKey() { return Optional.ofNullable(defaultPixKey); }

}
