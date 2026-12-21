package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.util.Objects;

@Embeddable
public class ValidityPeriod {

    @Column(name = "validity_start", nullable = false)
    private LocalDate start;

    @Column(name = "validity_end", nullable = false)
    private LocalDate end;

    protected ValidityPeriod() {}

    private ValidityPeriod(LocalDate start, LocalDate end) {
        this.start = start;
        this.end = end;
    }

    public static ValidityPeriod of(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new BusinessStoreException("Início e fim da validação são obrigatórios");
        }
        if (end.isBefore(start)) {
            throw new BusinessStoreException("O fim da validade não pode ser anterior ao início");
        }
        return new ValidityPeriod(start, end);
    }

    public boolean contains(LocalDate date) {
        return !date.isBefore(start) && !date.isAfter(end);
    }

    public boolean hasEndBefore(LocalDate date) {
        return end.isBefore(date);
    }

    public ValidityPeriod extendUntil(LocalDate newEnd) {
        if (newEnd == null || !newEnd.isAfter(this.end)) {
            throw new BusinessStoreException("A nova data de fim deve ser posterior ao fim atual da validade");
        }
        return new ValidityPeriod(start, newEnd);
    }

    public LocalDate getStart() {
        return start;
    }
    public LocalDate getEnd() {
        return end;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValidityPeriod other)) return false;
        return Objects.equals(start, other.start) && Objects.equals(end, other.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }
}
