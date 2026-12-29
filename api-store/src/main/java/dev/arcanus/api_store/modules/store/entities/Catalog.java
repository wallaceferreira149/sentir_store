package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.CatalogDeadlines;
import dev.arcanus.api_store.modules.store.value_objects.CatalogStatus;
import dev.arcanus.api_store.modules.store.value_objects.ValidityPeriod;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

import static dev.arcanus.api_store.modules.store.entities.Manufacturer.DEFAULT_MINIMUM_PIECES;

@Entity
@Table(name = "catalogs",
    uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_catalg_store_catalog_name",
                columnNames = {"store_id", "name"}
        )
    }
)
public class Catalog extends BaseEntity {

    public static final int NAME_MAX = 160;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id", nullable = false, updatable = false)
    private Manufacturer manufacturer;

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @Embedded
    private ValidityPeriod validity;

    @Column(nullable = false)
    private int minimumPieces = DEFAULT_MINIMUM_PIECES;

    @Embedded
    private CatalogDeadlines deadlines = CatalogDeadlines.defaults();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CatalogStatus status = CatalogStatus.DRAFT;

    protected Catalog() {}

    public Catalog(Store store, Manufacturer manufacturer, String name, ValidityPeriod validity) {
        if (!manufacturer.getStore().equals(store) || !manufacturer.isActive()) {
            throw new BusinessStoreException("Fabricante indisponível para a loja");
        }
        this.store = Objects.requireNonNull(store, "O catálogo deve pertencer a uma loja");
        this.manufacturer = Objects.requireNonNull(manufacturer, "O fabricante é obrigatório");
        this.validity = Objects.requireNonNull(validity, "A validade do catálogo é obrigatória");
        rename(name);
    }

    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do catálogo", NAME_MAX);
    }


    public void changeValidity(ValidityPeriod validity) {
        requireDraft();
        this.validity = Objects.requireNonNull(validity, "A validade é obrigatória");
    }

    public void changeMinimumPieces(int minimumPieces) {
        requireDraft();
        if (minimumPieces < 1) {
            throw new BusinessStoreException("O mínimo de peças deve ser pelo menos 1");
        }
        this.minimumPieces = minimumPieces;
    }

    public void changeDeadLines(CatalogDeadlines deadlines) {
        requireDraft();
        this.deadlines = Objects.requireNonNull(deadlines, "O prazo é obrigatório");
    }

    public void extendValidity(LocalDate newEnd) {
        if (status != CatalogStatus.PUBLISHED) {
            throw new BusinessStoreException("Só é possível prorrogar um catálogo publicado");
        }
        this.validity = validity.extendUntil(newEnd);
    }

    // --------- CICLO DE VIDA DO CATALOGO ----------
    public void publish(LocalDate today) {
        requireDraft();
        if (validity.hasEndBefore(today)) {
            throw new BusinessStoreException("Não é possível publicar um catálogo com a validade encerrada");
        }
        this.status = CatalogStatus.PUBLISHED;
    }

    public void close() {
        if (status != CatalogStatus.PUBLISHED) {
            throw new BusinessStoreException("Só é possível encerrar um catálogo publicado");
        }
        this.status = CatalogStatus.CLOSED;
    }

    // ---------- CONSULTAS -----------
    public boolean isOpenFor(LocalDate today) {
        return status == CatalogStatus.PUBLISHED && validity.contains(today);
    }

    public boolean hasReachedMinimum(int totalPieces) {
        return totalPieces >= minimumPieces;
    }

    public boolean belongsTo(Store ohter) {
        return store.equals(ohter);
    }

    // ---------- GETTERS ------------
    public Store getStore() { return store; }
    public Manufacturer getManufacturer() { return manufacturer; }
    public String getName() { return name; }
    public ValidityPeriod getValidity() { return validity; }
    public int getMinimumPieces() { return minimumPieces; }
    public CatalogDeadlines getDeadlines() { return deadlines; }
    public CatalogStatus getStatus() { return status; }

    // ---------- INTERNAL RULES -----------
    private void requireDraft() {
        if (status != CatalogStatus.DRAFT) {
            throw new BusinessStoreException("Este dado só pode ser alterado enquanto o catálogo estiver em rascunho");
        }
    }


}
