package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinesStoreException;
import jakarta.persistence.Embeddable;

import java.util.Locale;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

@Embeddable
public class Email {

    private static final Pattern EMAIL = Pattern.compile(
            "^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$");

    @Column(name = "email")
    private String email;

    protected Email() {
    }

    private Email(String email) {
        this.email = normalizeAndValidate(email);
    }

    public static Email of(String text) {
        return new Email(text);
    }

    private static String normalizeAndValidate(String text) {
        if (text == null || text.isBlank()) {
            throw new BusinesStoreException("O email é obrigatório");
        }

        String normalized = text.strip().toLowerCase(Locale.ROOT);

        if (normalized.length() > 254 || !EMAIL.matcher(normalized).matches()) {
            throw new BusinesStoreException("Email com formato inválido");
        }

        return normalized;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Email other)) return false;
        return Objects.equals(email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return email;
    }
}
