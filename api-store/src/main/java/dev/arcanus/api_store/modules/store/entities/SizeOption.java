package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.*;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "size_options",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_size_option_store_slug",
                columnNames = {"store_id", "slug"}
        )
)
public class SizeOption extends BaseEntity {

        public final static int SIZE_LABEL_MAX = 20;
        private final static int SLUG_MAX = 20;

        @ManyToOne(fetch = FetchType.LAZY, optional = false)
        @JoinColumn(name = "store_id", nullable = false, updatable = false)
        private Store store;

        @Column(nullable = false, length = SIZE_LABEL_MAX)
        private String label;

        @Column(nullable = false, length = SLUG_MAX)
        private String slug;

        @Column(nullable = false)
        private int sortOrder;

        @Column(nullable = false, name = "is_active")
        private boolean active = true;

        protected SizeOption() {}

        public SizeOption(Store store, String label, int sortOrder) {
                this.store = Objects.requireNonNull(store, "A loja da opção de tamanho é obrigatória");
                rename(label);
                changeSortOrder(sortOrder);
        }

        // ------------- Comportamento -------------
        public void rename(String label) {
                String normalized = TextNormalizer.requiredUpperCase(label, "Tamanho", SIZE_LABEL_MAX);
            this.slug = slugfy(normalized);
                this.label = normalized;
        }

        public void changeSortOrder(int sortOrder) {
                if (sortOrder < 0) {
                        throw new BusinessStoreException("A ordem do tamanho não pode ser negativa");
                }
                this.sortOrder = sortOrder;
        }

        public void activate() {
                this.active = true;
        }

        public void deactivate() {
                this.active = false;
        }

        // ------------- Consultas -------------
        public boolean belongsTo(Store other) {
                return this.store.equals(other);
        }

        // ------------- Internos -------------
        private static String slugfy(String value) {
                String slug = Normalizer.normalize(value, Normalizer.Form.NFD)
                        .replaceAll("\\p{M}","")
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-zA-Z0-9]+", "-")
                        .replaceAll("(^-+)|(-+$)","");
                if (slug.isEmpty()) {
                        throw new BusinessStoreException("A cor deve conter letras ou números");
                }
                if (slug.length() > SLUG_MAX) {
                        throw new BusinessStoreException("A cor excede " + SLUG_MAX + " caracteres");
                }
                return slug;
        }

        // ------------- getters -------------
        public Store getStore() { return this.store; }
        public String getLabel() { return this.label; }
        public String getSlug() { return this.slug; }
        public int getSortOrder() { return this.sortOrder; }
        public boolean isActive() { return this.active; }

}
