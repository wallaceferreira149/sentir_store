package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.modules.store.utils.TextNormalizer;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.Duration;
import java.util.Objects;

@Embeddable
public class CatalogDeadlines {

    public static final int DEFAULT_HOURS = 48;

    @Column(name = "confirmation_deadline_hours", nullable = false)
    private int confirmationHours;

    @Column(name = "stock_deadline_hours", nullable = false)
    private int stockHours;

    @Column(name = "payment_deadline_hours", nullable = false)
    private int paymentHours;

    protected CatalogDeadlines() {}
    private CatalogDeadlines(int confirmationHours, int stockHours, int paymentHours) {
        this.confirmationHours = normalizeHours(confirmationHours, "O prazo de confirmação");
        this.stockHours = normalizeHours(stockHours,"O prazo de estoque");
        this.paymentHours = normalizeHours(paymentHours, "O prazo de pagamento");
    }

    public static CatalogDeadlines of(int confirmationHours, int stockHours, int paymentHours) {
        return new CatalogDeadlines(confirmationHours, stockHours, paymentHours);
    }

    public static CatalogDeadlines defaults() {
        return new CatalogDeadlines(DEFAULT_HOURS, DEFAULT_HOURS, DEFAULT_HOURS);
    }

    public Duration confirmation() { return Duration.ofHours(confirmationHours); }
    public Duration stock() { return  Duration.ofHours(stockHours); }
    public Duration payment() { return  Duration.ofHours(paymentHours); }

    public int getConfirmationHours() { return confirmationHours; }
    public int getStockHours() { return stockHours; }
    public int getPaymentHours() { return paymentHours; }

    public int normalizeHours(int hours, String field) {
        return TextNormalizer.requirePositve(hours, field);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CatalogDeadlines other)) return false;
        return confirmationHours == other.confirmationHours
                && stockHours == other.stockHours
                && paymentHours == other.paymentHours;
    }

    @Override
    public int hashCode() {
        return Objects.hash(confirmationHours, stockHours, paymentHours);
    }
}
