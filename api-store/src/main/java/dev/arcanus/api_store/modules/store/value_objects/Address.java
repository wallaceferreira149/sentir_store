package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Objects;

@Embeddable
public class Address {

    public static final String NO_NUMBER = "S/N";

    public static final int STREET_MAX = 160;
    public static final int NUMBER_MAX = 20;
    public static final int COMPLEMENT_MAX = 80;
    public static final int NEIGHBORHOOD_MAX = 80;
    public static final int CITY_MAX = 80;

    @Column(nullable = false, length = 8)
    private String zipCode;

    @Column(nullable = false, length = STREET_MAX)
    private String street;

    @Column(nullable = false, length = STREET_MAX)
    private String number;

    @Column(length =  COMPLEMENT_MAX)
    private String complement;

    @Column(nullable = false, length = COMPLEMENT_MAX)
    private String neighborhood;

    @Column(nullable = false, length = CITY_MAX)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 2)
    private BrazilianState state;

    protected Address() {}

    private Address(Builder b) {
        this.zipCode = normalizeZipCode(b.zipCode);
        this.street = requireText(b.street, "Logradouro", STREET_MAX);
        this.number = isBlank(b.number) ? NO_NUMBER : requireText(b.number, "Número", NUMBER_MAX);
        this.complement = optionalText(b.complement, "Complemento", COMPLEMENT_MAX);
        this.neighborhood = requireText(b.neighborhood, "Bairro", NEIGHBORHOOD_MAX);
        this.city = requireText(b.city, "Cidade", CITY_MAX);
        this.state = Objects.requireNonNull(b.state, "UF é obrigatória");
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean hasNumber() {
        return !NO_NUMBER.equals(this.number);
    }

    public String getFormattedZipCode() {
        return this.zipCode.substring(0, 5) + "-" + this.zipCode.substring(5);
    }

    public String format() {
        var sb = new StringBuilder()
                .append(street)
                .append(", ")
                .append(number);
        if (complement != null) {
            sb.append(" - ").append(complement);
        }
        return sb.append(", ").append(neighborhood)
                .append(", ").append(city)
                .append("/").append(state.name())
                .append(", CEP ").append(getFormattedZipCode())
                .toString();
    }

    public String getZipCode() { return this.zipCode; }
    public String getStreet() { return this.street; }
    public String getNumber() { return this.number; }
    public String getComplement() { return this.complement; }
    public String getNeighborhood() { return this.neighborhood; }
    public String getCity() { return this.city; }
    public BrazilianState getState() { return this.state; }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address other)) return false;
        return Objects.equals(zipCode, other.zipCode)
                && Objects.equals(street, other.street)
                && Objects.equals(number, other.number)
                && Objects.equals(complement, other.complement)
                && Objects.equals(neighborhood, other.neighborhood)
                && Objects.equals(city, other.city)
                && state == other.state;
    }

    @Override
    public int hashCode() {
        return Objects.hash(zipCode, street, number, complement, neighborhood, city, state);
    }

    @Override
    public String toString() {
        return format();
    }

    private static String normalizeZipCode(String raw) {
        if (isBlank(raw)) {
            throw new BusinessStoreException("CEP é obrigatório");
        }
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() != 8) {
            throw new BusinessStoreException("CEP inválido: " + raw);
        }

        return digits;
    }

    private static String requireText(String value, String field, int maxLength) {
        if (isBlank(value)) {
            throw new BusinessStoreException(field + " é obrigatório");
        }
        return checkLength(value.strip(), field, maxLength);
    }

    private String optionalText(String value, String field, int maxLength) {
        return isBlank(value) ? null : checkLength(value.strip(), field, maxLength);
    }

    private static String checkLength(String value, String field, int maxLength) {
        if (value.length() > maxLength) {
            throw new BusinessStoreException(field + " deve ter no máximo " + maxLength + " caracteres");
        }
        return value;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

//    builder

    public static final class Builder {
        private String zipCode;
        private String street;
        private String number;
        private String complement;
        private String neighborhood;
        private String city;
        private BrazilianState state;

        private Builder() {}

        public Builder zipCode(String zipCode) {this.zipCode = zipCode; return this;}
        public Builder street(String street) {this.street = street; return this;}
        public Builder number(String number) {this.number = number; return this;}
        public Builder complement(String complement) {this.complement = complement; return this;}
        public Builder neighborhood(String neighborhood) {this.neighborhood = neighborhood; return this;}
        public Builder state(BrazilianState state) {this.state = state; return this;}
        public Builder state(String uf) {this.state = BrazilianState.fromCode(uf); return this;}

        public Address build() {
            return new Address(this);
        }
    }


}
