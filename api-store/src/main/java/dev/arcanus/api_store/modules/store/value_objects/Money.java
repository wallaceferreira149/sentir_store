package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

@Embeddable
public class Money {

    @Column(nullable = false)
    private long cents;

    protected Money() {
    }

    private Money(long cents) {
        if (cents < 0) {
            throw new BusinessStoreException("Valor deve ser positivo");
        }
        this.cents = cents;
    }

    public static Money zero() {
        return new Money(0L);
    }

    public static Money ofCents(long cents) {
        return new Money(cents);
    }

    public static Money of(BigDecimal reais) {
        if (reais == null) {
            throw new BusinessStoreException("O valor é obrigatório");
        }
        try {
            return new Money(reais.movePointRight(2).longValueExact());
        } catch (ArithmeticException e) {
            throw new BusinessStoreException("Valor inválido: utilize no máximo 2 casas decimais");
        }
    }

    public Money add(Money other) {
        Objects.requireNonNull(other, "O valor do calculo é obrigatório");
        try {
            return new Money(Math.addExact(this.cents, other.cents));
        } catch (ArithmeticException e) {
            throw new BusinessStoreException("O valor monetário excede o limite permitido");
        }
    }

    public Money subtract(Money other) {
        Objects.requireNonNull(other, "O valor do calculo é obrigatório");
//        if (other.cents > this.cents) {
//            throw new BusinessStoreException("O resultado da subtração não pode ser negativo");
//        }
        return new Money(this.cents - other.cents);
    }

    public Money subtractOrZero(Money other) {
        Objects.requireNonNull(other, "O valor do calculo é obrigatório");
        return other.cents >= this.cents ? zero() : new Money(this.cents - other.cents);
    }

    public Money multiply(int factor) {
        if (factor < 0) {
            throw new BusinessStoreException("O fator de multiplicação não pode ser negativo");
        }
        try {
            return new Money(Math.multiplyExact(this.cents, (long) factor));
        } catch (ArithmeticException e) {
            throw new BusinessStoreException("O valor monetário excede o limite permitido");
        }
    }

    public Money percentage(BigDecimal percent) {
        if (percent == null || percent.signum() < 0) {
            throw new BusinessStoreException("Percentual inválido");
        }
        long result = BigDecimal.valueOf(cents)
                .multiply(percent)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_EVEN)
                .longValueExact();

        return new Money(result);
    }

    public boolean isNegative() {
        return this.cents < 0;
    }

    public boolean isZero() {
        return this.cents == 0;
    }

    public boolean isGreaterThan(Money other) {
        Objects.requireNonNull(other, "O valor para comparação é obrigatório");
        return this.cents > other.cents;
    }

    public long toCents() {
        return cents;
    }

    public BigDecimal toReais() {
        return BigDecimal.valueOf(cents, 2);
    }

    public String format() {
        return NumberFormat.getCurrencyInstance(Locale.of("pt", "BR")).format(toReais());
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Money m && cents == m.cents);
    }

    @Override
    public int hashCode() {
        return Long.hashCode(cents);
    }

    @Override
    public String toString() {
        return format();
    }
}
