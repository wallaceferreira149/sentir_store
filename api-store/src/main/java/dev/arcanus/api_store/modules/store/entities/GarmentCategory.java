package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinesStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.*;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(
        name = "garment_categories",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_garment_categories",
                columnNames = {"store_id","slug"}
        )
)
public class GarmentCategory extends BaseEntity {

    private static final int NAME_MAX = 60;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @Column(nullable = false, updatable = false, length = NAME_MAX)
    private String slug;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected  GarmentCategory() {}

    public GarmentCategory(Store store, String name) {
        this.store = Objects.requireNonNull(store, "A loja da categoria é obrigatória");
        rename(name);
        this.slug = slugfy(this.name);
    }

    public String getName() { return this.name; }
    public Store getStore() { return this.store; }
    public String getSlug() { return this.slug; }
    public boolean isActive() { return this.active; }

    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Categoria", NAME_MAX);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public boolean belongsTo(Store other) {
        return store.equals(other);
    }

    public static String slugfy(String name) {
        String slug = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}","")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+)|(-+$)", "");

        if (slug.isEmpty()) {
            throw new BusinesStoreException("O nome da categoria deve conter letras ou números");
        }

        return slug;
    }

}
