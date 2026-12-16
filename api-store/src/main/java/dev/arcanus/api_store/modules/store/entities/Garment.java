package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinesStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.*;
import org.apache.catalina.User;

import java.util.Objects;

@Entity
@Table(
        name = "garments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_garment_catalog_code",
                columnNames = {"catalog_id", "code"}))
public class Garment extends BaseEntity {

    public static final int CODE_MAX = 60;
    public static final int COLOR_MAX = 60;
    public static final int SIZE_MAX = 20;
    public static final int PHOTO_KEY_MAX = 255;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn( name = "catalog_id", nullable = false, updatable = false)
    private Catalog catalog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_id", nullable = false)
    private GarmentCategory category;

    @Column(nullable = false, length = CODE_MAX)
    private String code;

    @Column(nullable = false, length = COLOR_MAX)
    private String color;

    @Column(nullable = false, length = SIZE_MAX)
    private String size;

    @Column(name = "cost_in_cents")
    private Long costInCents;

    @Column(length =  PHOTO_KEY_MAX)
    private String photoKey;

    @ManyToOne()
    private User createdBy;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Garment() {}

    public Garment(Catalog catalog, GarmentCategory category, User createdBy, String code, String color, String size) {
        this.catalog = Objects.requireNonNull(catalog, "O catálogo é obrigatório");
        this.createdBy = createdBy;
        changeCode(code);
        changeColor(color);
        changeSize(size);
        recategorize(category);
    }

    public boolean hasPhoto() { return photoKey != null; }
    public boolean hasCost() { return costInCents != null; }
    public boolean belongsTo(Store store) { return catalog.getStore().equals(store); }

    public Catalog getCatalog() { return catalog; }
    public GarmentCategory getCategory() { return category; }
    public String getCode() { return code; }
    public String getColor() { return color; }
    public String getSize() { return size; }
    public Long getCostInCents() { return costInCents; }
    public String getPhotoKey() { return photoKey; }
    public User getCreatedBy() { return createdBy; }
    public boolean isActive() { return active; }

    public void changeCode(String code) {
        this.code = TextNormalizer.requiredUpperCase(code, "Código", CODE_MAX);
    }

    public void changeColor(String color) {
        this.color = TextNormalizer.requiredLowerCase(color, "Cor", COLOR_MAX);
    }

    public void changeSize(String size) {
        this.size = TextNormalizer.requiredUpperCase(size, "Cor", SIZE_MAX);
    }

    public void recategorize(GarmentCategory category) {
        Objects.requireNonNull(category, "A categoria é obrigatória");
        if (!category.belongsTo(catalog.getStore())) {
            throw new BusinesStoreException("A categoria não pertence a loja desse catálogo");
        }
        if (!category.isActive()) {
            throw new BusinesStoreException("A categoria não está ativa");
        }
        this.category = category;
    }

    public void changeCost(Long costInCents) {
        if (costInCents != null && costInCents <0) {
            throw new BusinesStoreException("O custo da peça não pode ser negativo");
        }
        this.costInCents = costInCents;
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
