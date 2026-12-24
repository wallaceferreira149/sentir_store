package dev.arcanus.api_store.modules.store.entities;


import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "garments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_garment_catalog_code",
                columnNames = {"catalog_id", "code"}
        )
)
public class Product extends BaseEntity {

    public static final int CODE_MAX = 60;
    public static final int NAME_MAX = 100;
    public static final int PHOTO_KEY_MAX = 255;
    public static final int NOTES_MAX = 255;
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);


    // Mantidos temporariamente para ChoiceRecord/CustomerOrderItem.
    // O ideal é mover esses limites para ColorOption/SizeOption.
    public static final int COLOR_MAX = 60;
    public static final int SIZE_MAX = 20;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_id", nullable = false, updatable = false)
    private Catalog catalog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @Column(length = CODE_MAX)
    private String code;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @Column(nullable = false)
    private BigDecimal comissionPercent = new BigDecimal("15.00");

    @ManyToMany
    @JoinTable(
            name = "product_color_options",
            joinColumns = @JoinColumn(name = "product_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "color_option_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_product_color_option",
                    columnNames = {"product_id", "color_option_id"}
            )
    )
    private Set<ColorOption> colors = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(
            name = "product_size_options",
            joinColumns = @JoinColumn(name = "product_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "size_option_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_product_size_option",
                    columnNames = {"product_id", "size_option_id"}
            )
    )
    private Set<SizeOption> sizes = new LinkedHashSet<>();

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "cost_in_cents"))
    private Money cost;

    @Column(name = "commission_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercent = new BigDecimal("15.00");

    @Column(length = PHOTO_KEY_MAX)
    private String photoKey;

    @Column(length = NOTES_MAX)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Product() {}

    public Product(Catalog catalog, ProductCategory category, User createdBy, String name, BigDecimal comissionPercent) {
        this.catalog = Objects.requireNonNull(catalog, "O catálogo é obrigatório");
        this.createdBy = createdBy;
        changeName(name);
        recategorize(category);

    }

    // ---------- opções de cor e tamanho ----------

    public void addColor(ColorOption color) {
        checkColor(color);
        colors.add(color);
    }

    public void removeColor(ColorOption color) {
        checkColor(color);
        colors.remove(color);
    }

    private void checkColor(ColorOption color) {
        Objects.requireNonNull(color, "A cor é obrigatória");
        if (!color.belongsTo(catalog.getStore())) {
            throw new BusinessStoreException("A cor não pertence à loja deste produto");
        }
        if (!color.isActive()) {
            throw new BusinessStoreException("A cor informada não está ativa");
        }
    }

    public void addSize(SizeOption size) {
        checkSize(size);
        sizes.add(size);
    }

    public void removeSize(SizeOption size) {
        checkSize(size);
        sizes.remove(size);
    }

    private void checkSize(SizeOption size) {
        Objects.requireNonNull(size, "O tamanho é obrigatório");
        if (!size.belongsTo(catalog.getStore())) {
            throw new BusinessStoreException("O tamanho não pertence à loja deste produto");
        }
        if (!size.isActive()) {
            throw new BusinessStoreException("O tamanho informado não está ativo");
        }
    }

    private boolean offersColor(ColorOption color) {
        return color != null
                && color.isActive()
                && color.belongsTo(catalog.getStore())
                && colors.contains(color);
    }

    private boolean offersSize(SizeOption size) {
        return size != null
                && size.isActive()
                && size.belongsTo(catalog.getStore())
                && sizes.contains(size);
    }

    public void requireOffers(ColorOption color, SizeOption size) {
        if (!offersColor(color)) {
            throw new BusinessStoreException("A cor selecionada não está disponível para este produto");
        }
        if (!offersSize(size)) {
            throw new BusinessStoreException("O tamanho selecionado não está disponível para este produto");
        }
    }

    private boolean hasActiveColor() {
        return colors.stream().anyMatch(ColorOption::isActive);
    }

    private boolean hasActiveSize() {
        return sizes.stream().anyMatch(SizeOption::isActive);
    }

    public boolean isOrderable() {
        return active && hasActiveColor() && hasActiveSize();
    }


    // ---------- comportamento da entidade ----------

    public void changeCode(String code) {
        this.code = TextNormalizer.optionalUpperCase(code, "Código", CODE_MAX);
    }

    public void changeName(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do produto", NAME_MAX);
    }

    public void changeComssionPercent(BigDecimal comission) {
        catalog.requireDraft();
        this.comissionPercent = normalizeComission(comission);

    }

    public void recategorize(ProductCategory category) {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        if (!category.belongsTo(catalog.getStore())) {
            throw new BusinessStoreException("A categoria não pertence à loja desse catálogo");
        }
        if (!category.isActive()) {
            throw new BusinessStoreException("A categoria não está ativa");
        }
        this.category = category;
    }

    public void changeCost(Money cost) {
        catalog.requireDraft();
        if (cost != null && cost.isNegative()) {
            throw new BusinessStoreException("O custo da peça não pode ser negativo");
        }
        this.cost = cost;
    }

    public void changeCommission(BigDecimal percent) {
        catalog.requireDraft();
        if (percent != null
                && (percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new BusinessStoreException("O percentual de comissão deve estar entre 0 e 100");
        }
        this.comissionPercent = percent;
    }

    public void attachPhoto(String photoKey) {
        this.photoKey = TextNormalizer.requiredText(photoKey, "Foto", PHOTO_KEY_MAX);
    }

    public void removePhoto() {
        this.photoKey = null;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    // ---------- consultas ----------

    public boolean hasPhoto() {
        return photoKey != null;
    }

    public boolean hasCost() {
        return cost != null;
    }

    public boolean belongsTo(Store store) {
        return store != null && catalog.getStore().equals(store);
    }

    public BigDecimal effectiveComissionPercent() {
        return comissionPercent != null ? comissionPercent : catalog.getComissionPercent();
    }

    public Money unitPrice() {
        if (!hasCost()) {
            throw new BusinessStoreException("O produto ainda não tem custo definido");
        }
        return cost.add(cost.percentage(effectiveComissionPercent()));
    }

    // ---------- getters ----------

    private static BigDecimal normalizeComission(BigDecimal percent) {
        if (percent == null) {
            throw new BusinessStoreException("A comissão é obrigatória");
        }

        if (percent.signum() < 0 || percent.compareTo(ONE_HUNDRED) > 0) {
            throw new BusinessStoreException("A comissão deve estar entre 0 e 100%");
        }

        return percent.setScale(2, RoundingMode.HALF_UP);
    }

    // ---------- getters ----------

    public Catalog getCatalog() { return catalog; }
    public ProductCategory getCategory() { return category; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public Money getCost() { return cost; }
    public BigDecimal getComissionPercent() { return comissionPercent; }
    public String getPhotoKey() { return photoKey; }
    public String getNotes() { return notes; }
    public User getCreatedBy() { return createdBy; }
    public boolean isActive() { return active; }
    public Set<ColorOption> getColors() {
        return Collections.unmodifiableSet(colors);
    }

    public Set<SizeOption> getSizes() {
        return Collections.unmodifiableSet(sizes);
    }
}
