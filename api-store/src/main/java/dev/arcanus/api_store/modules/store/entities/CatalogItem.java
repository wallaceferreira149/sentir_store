package dev.arcanus.api_store.modules.store.entities;

import dev.arcanus.api_store.domain.entities.BaseEntity;
import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.value_objects.Money;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Representa a oferta de um produto dentro de um catálogo.
 * <p>
 * É a entidade associativa do relacionamento muitos-para-muitos entre
 * {@link Catalog} e {@link Product}: um catálogo reúne vários produtos, e um
 * produto pode ser relançado em outros catálogos (temporadas, promoções etc.).
 * <p>
 * Guarda os dados que variam conforme o catálogo, como o custo da peça.
 * Os dados próprios do produto (código, nome, categoria, foto) permanecem em
 * {@link Product}.
 * <p>
 * É criado e alterado somente por meio do {@link Catalog}, que garante as
 * regras de inclusão.
 */
@Entity
@Table(
        name = "catalog_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_catalog_item_product",
                columnNames = {"catalog_id", "product_id"}
        )
)
public class CatalogItem extends BaseEntity {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "catalog_id", nullable = false, updatable = false)
    private Catalog catalog;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;

    @Embedded
    @AttributeOverride(name = "cents", column = @Column(name = "cost_in_cents"))
    private Money originalCost; //valor de custo cheio, sem nenhum desconto

    @Column(name = "commission_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercent = new BigDecimal("15.00"); //valor da comissão da loja

    protected CatalogItem() {
    }

    CatalogItem(Catalog catalog, Product product, Money cost, BigDecimal commissionPercent) {
        this.catalog = Objects.requireNonNull(catalog, "O catálogo do item é obrigatório");
        this.product = Objects.requireNonNull(product, "O produto de referência é obrigatório");
        changeCost(cost);
        if (commissionPercent != null) {
            changeCommissionPercent(commissionPercent);
        }
    }

    // ---------- comportamento da entidade ----------

    // ---------- internos ----------
    private static BigDecimal normalizeCommission(BigDecimal percent) {
        if (percent == null) {
            throw new BusinessStoreException("A comissão é obrigatória");
        }

        if (percent.signum() < 0 || percent.compareTo(ONE_HUNDRED) > 0) {
            throw new BusinessStoreException("A comissão deve estar entre 0 e 100%");
        }

        return percent.setScale(2, RoundingMode.HALF_UP);
    }

    public void changeCost(Money cost) {
        catalog.requireDraft();
        if (cost != null && cost.isNegative()) {
            throw new BusinessStoreException("O custo da peça não pode ser negativo");
        }
        this.originalCost = cost;
    }

    public void changeCommissionPercent(BigDecimal commission) {
        catalog.requireDraft();
        this.commissionPercent = normalizeCommission(commission);
    }

    // ---------- consultas ----------

    public boolean hasCost() {
        return originalCost != null;
    }

    private Money unitCost() { //preço de custo da loja, considerando o desconto da fabricante
        if (!hasCost()) {
            throw new BusinessStoreException("O produto ainda não tem custo definido");
        }
        return originalCost.subtract(originalCost.percentage(getCatalog().getSupplierDiscountPercent()));
    }

    public Money commission() { //comissão da loja sempre sobre o preço original da peça
        return originalCost.percentage(commissionPercent);
    }

    public Money unitPrice() { //preço para o cliente da peça, ainda sem o frete
        return unitCost().add(commission());
    }

    // ---------- getters ----------

    public Catalog getCatalog() {
        return this.catalog;
    }

    public Product getProduct() {
        return this.product;
    }

    public Money getOriginalCost() {
        return originalCost;
    }

    public BigDecimal getCommissionPercent() {
        return commissionPercent;
    }
}
