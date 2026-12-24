package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.modules.store.entities.ColorOption;
import dev.arcanus.api_store.modules.store.entities.Product;
import dev.arcanus.api_store.modules.store.entities.ProductCategory;
import dev.arcanus.api_store.modules.store.entities.SizeOption;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Embeddable
public class ChoiceRecord {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @Column(name = "product_size_option", nullable = false)
    private SizeOption sizeOption;

    @Column(name = "product_color_option", nullable = false)
    private ColorOption colorOption;

    @Column(nullable = false)
    private Instant chosenAt;

    protected ChoiceRecord() {}

    private ChoiceRecord(ProductCategory category, SizeOption size, ColorOption color, Instant chosenAt) {
        this.category = Objects.requireNonNull(category, "Categoria é obrigatória");
        this.sizeOption = Objects.requireNonNull(sizeOption, "A opção de tamanho é obrigatória");
        this.colorOption = Objects.requireNonNull(colorOption, "A opção de cor é obrigatória");
        this.chosenAt = Objects.requireNonNull(chosenAt, "Data da escolha é obrigatória");
    }

    public ProductCategory getCategory() { return this.category; }
    public String getSize() { return this.size; }
    public String getColor() { return this.color; }
    public Instant getChosenAt() { return this.chosenAt; }

    public static ChoiceRecord from(Product product, Instant chosenAt) {
        Objects.requireNonNull(product, "A peça é obrigatória");
        return new ChoiceRecord(product.getCategory(), product.getSize(), product.getColor(), chosenAt);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChoiceRecord other)) return false;
        return category == other.category
                && Objects.equals(size, other.size)
                && Objects.equals(color, other.color)
                && Objects.equals(chosenAt, other.chosenAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, size, color, chosenAt);
    }
}
