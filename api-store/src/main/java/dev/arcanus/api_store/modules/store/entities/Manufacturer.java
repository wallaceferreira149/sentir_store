package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.PhoneConverter;
import dev.arcanus.api_store.modules.store.utils.SlugGenerator;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Address;
import dev.arcanus.api_store.modules.store.value_objects.Email;
import dev.arcanus.api_store.modules.store.value_objects.Phone;
import dev.arcanus.api_store.modules.store.value_objects.PixKey;
import jakarta.persistence.*;
import org.hibernate.validator.constraints.br.CNPJ;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(
        name = "manufacturers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_manufacturer_store_slug",
                        columnNames = {"store_id", "slug"}
                ),
                @UniqueConstraint(
                        name = "uk_manufacturer_store_cnpj",
                        columnNames = {"store_id", "cnpj"}
                )
        }
)
public class Manufacturer extends BaseEntity {

    public static final int NAME_MAX = 160;
    public static final int DEFAULT_MINIMUM_PIECES = 12;
    public static final int WEBSITE_MAX = 200;
    public static final int INSTAGRAM_MAX = 50;
    public static final int NOTES_MAX = 1000;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    // ---------- Dados do fabricante -----------

    @Column(nullable = false, length =  NAME_MAX)
    private String name;

    @Column(nullable = false, unique = true, length = SlugGenerator.SLUG_MAX)
    private String slug;

    @Column(length = NAME_MAX)
    private String legalName;

    @CNPJ(format = CNPJ.Format.ALPHANUMERIC, message = "CNPJ inválido")
    @Column(length = 14)
    private String cnpj;

    // ---------- Contato -----------


    @Embedded
    private Email email;

    @Column(length = WEBSITE_MAX)
    private String website;

    @Column(length = INSTAGRAM_MAX)
    private String instagram;

    @Embedded
    private Address address;

    // ---------- Condições comerciais -----------

    @Column(precision = 12, scale = 2)
    private BigDecimal minimumOrderValue;

    @Embedded
    @AttributeOverride(name = "type", column = @Column(name = "pix_key_tpe", length = 10))
    @AttributeOverride(name = "value", column = @Column(name = "pix_key", length = PixKey.MAX_LENGTH))
    private PixKey pixKey;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(length = NOTES_MAX)
    private String notes;

    protected Manufacturer() {}

    public Manufacturer(Store store, String name) {
        this.store = Objects.requireNonNull(store, "A loja que o fabricante atende é obrigatória");
        rename(name);
    }

    // ---------- BEHAVIOR -----------

    public void rename(String name) {

        this.name = TextNormalizer.requiredText(name, "Nome do fabricante", NAME_MAX);
        this.slug = SlugGenerator.from(name);
    }

    public void updateLegalData(String legalName, String cnpj) {
        this.legalName = TextNormalizer.optionalText(legalName, "Nome legal", NAME_MAX);
        this.cnpj = TextNormalizer.normalizeOptionalCnpj(cnpj);
    }

    public void changeEmail(String email) {
        this.email = email == null || email.isBlank()
                ? null
                : Email.of(email);
    }

    public void updateOnlinePresence(String website, String instagram) {
        this.website = TextNormalizer.optionalText(website, "Nome website", WEBSITE_MAX);
        if (instagram == null || instagram.isBlank()) {
            return;
        }
        String handle = instagram.strip().replaceFirst("^@", "").toLowerCase(Locale.ROOT);
        if (!handle.matches("[a-z0-9._]{1," + INSTAGRAM_MAX + "}")) {
            throw new BusinessStoreException("Usuário do Instagram inválido");
        }
        this.instagram = handle;
    }

    public void changeAddress(Address newAddress) {
        this.address = Objects.requireNonNull(newAddress, "Endereço é obrigatório");
    }

    public void changeOrderTerms(BigDecimal minimumOrderValue) {

        BigDecimal value = minimumOrderValue == null
                ? null
                : minimumOrderValue.setScale(2, RoundingMode.HALF_UP);
        if (value != null && value.signum() <= 0) {
            throw new BusinessStoreException("O valor mínimo do pedido deve ser positivo");
        }
        this.minimumOrderValue = value;
    }

    public void changePixKey(String value) {
        this.pixKey = PixKey.parse(value);
    }

    public void changeNotes(String notes) {
        this.notes = TextNormalizer.requiredText(notes, "Observações", NOTES_MAX);
    }

    public void activate() { this.active = true; }
    public void deactivate() { this.active = false; }


    // --------------- READ -----------
    public Store getStore() { return store; }
    public String getName() { return name; }
    public String getSlug() { return slug; }                                   // NOVO
    public String getLegalName() { return legalName; }                         // NOVO
    public String getCnpj() { return cnpj; }                                   // NOVO
    public Email getEmail() { return email; }                                  // ALTERADO
    public String getWebsite() { return website; }                             // NOVO
    public String getInstagram() { return instagram; }                         // NOVO
    public BigDecimal getMinimumOrderValue() { return minimumOrderValue; }     // NOVO
    public Optional<PixKey> getPixKey() { return Optional.ofNullable(pixKey); } // NOVO
    public String getNotes() { return notes; }                                 // NOVO
    public boolean isActive() { return active; }

}
