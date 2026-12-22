package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import jakarta.persistence.*;
import jakarta.validation.OverridesAttribute;
import org.apache.catalina.User;

import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(
        name = "garments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_garment_catalog_code",
                columnNames = {"catalog_id", "code"}))
public class Product extends BaseEntity {

    // Cada produto registra apenas uma opção de tamanho e cor

    public static final int CODE_MAX = 60;
    public static final int NAME_MAX = 100;
    public static final int COLOR_MAX = 60;
    public static final int SIZE_MAX = 20;
    public static final int PHOTO_KEY_MAX = 255;
    public static final int NOTES_MAX = 255;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn( name = "catalog_id", nullable = false, updatable = false)
    private Catalog catalog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @Column(length = CODE_MAX)
    private String code;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @ManyToMany
    @JoinTable(
            name = "product_color_options",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "color_option_id")
    )
    private Set<ColorOption> colors = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(
            name = "product_size_options",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "size_option_id")
    )
    private Set<SizeOption> sizes = new LinkedHashSet<>();

    @Embedded
    @AttributeOverride(name = "cost_in_cents", column = @Column(name = "cost_in_cents"))
    private Money cost;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal comissionPercent;

    @Column(length =  PHOTO_KEY_MAX)
    private String photoKey;

    @Column(length = NOTES_MAX)
    private String notes;

    @ManyToOne()
    private User createdBy;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Product() {}

    public Product(Catalog catalog, ProductCategory category,
                   User createdBy, String name, String color, String size) {
        this.catalog = Objects.requireNonNull(catalog, "O catálogo é obrigatório");
        this.createdBy = createdBy;
        changeName(name);
        changeColor(color);
        changeSize(size);
        recategorize(category);
    }

    // ---------- consultas ----------

    public boolean hasPhoto() { return photoKey != null; }
    public boolean hasCost() { return cost != null; }
    public boolean belongsTo(Store store) { return catalog.getStore().equals(store); }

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

    public Catalog getCatalog() { return catalog; }
    public ProductCategory getCategory() { return category; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public String getSize() { return size; }
    public Money getCost() { return cost; }
    public BigDecimal getComissionPercent() { return comissionPercent;}
    public String getPhotoKey() { return photoKey; }
    public User getCreatedBy() { return createdBy; }
    public boolean isActive() { return active; }

    // ---------- comportamento da entidade ----------

    public void changeCode(String code) {
        this.code = TextNormalizer.optionalUpperCase(code, "Código", CODE_MAX);
    }

    public void changeName(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do produto", NAME_MAX);
    }

    public void changeColor(String color) {
        this.color = TextNormalizer.requiredLowerCase(color, "Cor", COLOR_MAX);
    }

    public void changeSize(String size) {
        this.size = TextNormalizer.requiredUpperCase(size, "Cor", SIZE_MAX);
    }

    public void recategorize(ProductCategory category) {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        if (!category.belongsTo(catalog.getStore())) {
            throw new BusinessStoreException("A categoria não pertence a loja desse catálogo");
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
        if (percent != null && (percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0 )) {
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

}
