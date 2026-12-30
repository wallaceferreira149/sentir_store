package dev.arcanus.api_store.modules.store.entities;


import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.auth.entites.User;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "products",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_product_manufacturer_code",
                columnNames = {"manufacturer_id", "code"}
        )
)
public class Product extends BaseEntity {

    public static final int CODE_MAX = 60;
    public static final int NAME_MAX = 100;
    public static final int PHOTO_KEY_MAX = 255;
    public static final int NOTES_MAX = 255;
    // Mantidos temporariamente para ChoiceRecord/CustomerOrderItem.
    // O ideal é mover esses limites para ColorOption/SizeOption.
    public static final int COLOR_MAX = 60;
    public static final int SIZE_MAX = 20;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manufacturer_id", nullable = false, updatable = false)
    private Manufacturer manufacturer;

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

    @Column(length = PHOTO_KEY_MAX)
    private String photoKey;

    @Column(length = NOTES_MAX)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Product() {
    }

    public Product(Manufacturer manufacturer, ProductCategory category, User createdBy, String name, BigDecimal comissionPercent) {
        this.manufacturer = Objects.requireNonNull(manufacturer, "O fabricante é obrigatório");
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
        if (!color.belongsTo(manufacturer.getStore())) {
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
        if (!size.belongsTo(manufacturer.getStore())) {
            throw new BusinessStoreException("O tamanho não pertence à loja deste produto");
        }
        if (!size.isActive()) {
            throw new BusinessStoreException("O tamanho informado não está ativo");
        }
    }

    private boolean offersColor(ColorOption color) {
        return color != null
                && color.isActive()
                && color.belongsTo(manufacturer.getStore())
                && colors.contains(color);
    }

    private boolean offersSize(SizeOption size) {
        return size != null
                && size.isActive()
                && size.belongsTo(manufacturer.getStore())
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


    // ---------- comportamento da entidade ----------

    public boolean isOrderable() {
        return active && hasActiveColor() && hasActiveSize();
    }

    public void changeCode(String code) {
        this.code = TextNormalizer.optionalUpperCase(code, "Código", CODE_MAX);
    }

    public void changeName(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do produto", NAME_MAX);
    }

    public void recategorize(ProductCategory category) {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        if (!category.belongsTo(manufacturer.getStore())) {
            throw new BusinessStoreException("A categoria não pertence à loja desse catálogo");
        }
        if (!category.isActive()) {
            throw new BusinessStoreException("A categoria não está ativa");
        }
        this.category = category;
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

    // ---------- consultas ----------

    public void deactivate() {
        this.active = false;
    }

    public boolean hasPhoto() {
        return photoKey != null;
    }

    public boolean belongsTo(Store store) {
        return store != null && manufacturer.getStore().equals(store);
    }

    // ---------- getters ----------

    public Manufacturer getManufacturer() {
        return manufacturer;
    }

    public ProductCategory getCategory() {
        return category;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getPhotoKey() {
        return photoKey;
    }

    public String getNotes() {
        return notes;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public boolean isActive() {
        return active;
    }

    public Set<ColorOption> getColors() {
        return Collections.unmodifiableSet(colors);
    }

    public Set<SizeOption> getSizes() {
        return Collections.unmodifiableSet(sizes);
    }
}
