package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.modules.store.entities.Garment;
import dev.arcanus.api_store.modules.store.entities.GarmentCategory;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;

@Embeddable
public class ChoiceRecord {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private GarmentCategory category;

    @Column(name = "garment_size", nullable = false, length =  Garment.SIZE_MAX)
    private String size;

    @Column(name = "garment_color", length =  Garment.COLOR_MAX)
    private String color;

    @Column(nullable = false)
    private Instant chosenAt;

    protected ChoiceRecord() {}

    public ChoiceRecord(GarmentCategory category, String size, String color, Instant chosenAt) {
        this.category = Objects.requireNonNull(category, "Categoria é obrigatória");
        this.size = normalizeSize(size);
        this.color = normalizeColor(color);
        this.chosenAt = Objects.requireNonNull(chosenAt, "Data da escolha é obrigatória");
    }

    public GarmentCategory getCategory() { return this.category; }
    public String getSize() { return this.size; }
    public String getColor() { return this.color; }
    public Instant getChosenAt() { return this.chosenAt; }

    public static ChoiceRecord from(Garment garment, Instant chosenAt) {
        Objects.requireNonNull(garment, "A peça é obrigatória");
        return new ChoiceRecord(garment.getCategory(), garment.getSize(), garment.getColor(), chosenAt);
    }

    public static String normalizeSize(String size) {
        return TextNormalizer.requiredUpperCase(size, "Tamanho", Garment.SIZE_MAX);
    }

    public static String normalizeColor(String color) {
        return TextNormalizer.optionalLowerCase(color, "Cor", Garment.COLOR_MAX);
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
