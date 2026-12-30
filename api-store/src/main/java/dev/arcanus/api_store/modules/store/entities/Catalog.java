package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import dev.arcanus.api_store.modules.store.value_objects.CatalogDeadlines;
import dev.arcanus.api_store.modules.store.value_objects.CatalogStatus;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import dev.arcanus.api_store.modules.store.value_objects.ValidityPeriod;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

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

    public static final int NAME_MAX = 200;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, updatable = false)
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturer_id", nullable = false, updatable = false)
    private Manufacturer manufacturer;

    @OneToMany(mappedBy = "catalog", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<CatalogItem> productCatalogItems = new HashSet<>();

    @Column(nullable = false, length = NAME_MAX)
    private String name;

    @Embedded
    private ValidityPeriod validity;

    @Column(nullable = false)
    private int minimumPieces = DEFAULT_MINIMUM_PIECES;

    @Column(precision = 12, scale = 2)
    private BigDecimal minimumOrderValue;

    // desconto geral do fabricante para determinado catálogo
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal supplierDiscountPercent = BigDecimal.ZERO;

    @Embedded
    private CatalogDeadlines deadlines = CatalogDeadlines.defaults();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CatalogStatus status = CatalogStatus.DRAFT;

    // ---------- Construtores ----------
    protected Catalog() {
    }

    public Catalog(Store store, Manufacturer manufacturer, String name, ValidityPeriod validity) {
        if (!manufacturer.getStore().equals(store) || !manufacturer.isActive()) {
            throw new BusinessStoreException("Fabricante indisponível para a loja");
        }
        this.store = Objects.requireNonNull(store, "O catálogo deve pertencer a uma loja");
        this.manufacturer = Objects.requireNonNull(manufacturer, "O fabricante é obrigatório");
        this.validity = Objects.requireNonNull(validity, "A validade do catálogo é obrigatória");
        rename(name);
    }

    // ---------- Comportamento da entidade ----------

    public void rename(String name) {
        this.name = TextNormalizer.requiredText(name, "Nome do catálogo", NAME_MAX);
    }

    public void changeValidity(ValidityPeriod validity) {
        requireDraft();
        this.validity = Objects.requireNonNull(validity, "A validade é obrigatória");
    }

    public void changeOrderTerms(BigDecimal minimumOrderValue, int minimumPieces) {
        requireDraft();
        BigDecimal value = minimumOrderValue == null
                ? null
                : minimumOrderValue.setScale(2, RoundingMode.HALF_UP);
        if (value != null && value.signum() <= 0) {
            throw new BusinessStoreException("O valor mínimo do pedido deve ser positivo");
        }
        this.minimumOrderValue = value;

        if (minimumPieces < 1) {
            throw new BusinessStoreException("O mínimo de peças deve ser pelo menos 1");
        }
        this.minimumPieces = minimumPieces;
    }

    public void changeSupplierDiscount(BigDecimal percent) {
        requireDraft();
        if (percent == null || percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) >= 0) {
            throw new BusinessStoreException("O valor da porcentagem do desconto deve ser de 0 até menos que 100");
        }
        this.supplierDiscountPercent = percent;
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

    // --------- CICLO DE VIDA DOS PRODUTOS DO CATALOGO ----------

    public void addProduct(Product product, Money cost, BigDecimal commissionPercent) {
        requireDraft();
        if (!product.getManufacturer().equals(this.manufacturer) || !product.isActive()) {
            throw new BusinessStoreException("Produto indisponível para esse catálogo");
        }
        if (productCatalogItems.stream().anyMatch(item -> item.getProduct().equals(product))) {
            throw new BusinessStoreException("Produto já incluído no catálogoo");
        }
        productCatalogItems.add(new CatalogItem(this, product, cost, commissionPercent));
    }

    public void removeProduct(Product product) {
        requireDraft();
        if (!productCatalogItems.removeIf(item -> item.getProduct().equals(product))) {
            throw new BusinessStoreException("Produto não está nesse catálogo");
        }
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
    public Store getStore() {
        return store;
    }

    public Manufacturer getManufacturer() {
        return manufacturer;
    }

    public String getName() {
        return name;
    }

    public ValidityPeriod getValidity() {
        return validity;
    }

    public int getMinimumPieces() {
        return minimumPieces;
    }

    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public BigDecimal getSupplierDiscountPercent() {
        return supplierDiscountPercent;
    }


    public CatalogDeadlines getDeadlines() {
        return deadlines;
    }

    public CatalogStatus getStatus() {
        return status;
    }

    // ---------- INTERNAL RULES -----------
    protected void requireDraft() {
        if (status != CatalogStatus.DRAFT) {
            throw new BusinessStoreException("Este dado só pode ser alterado enquanto o catálogo estiver em rascunho");
        }
    }
}
