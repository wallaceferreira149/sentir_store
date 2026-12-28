package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import dev.arcanus.api_store.modules.store.utils.TextNormalizer;

import java.util.regex.Pattern;

public final class Phone {

    private static final String COUNTRY_CODE = "55";
    private static final Pattern DDD_AND_NUMBER = Pattern.compile("^[1-9]{2}[0-9]{8,9}$");

    private final String areaCode;
    private final String localNumber;

    private Phone(String areaCode, String localNumber) {
        this.areaCode = areaCode;
        this.localNumber = localNumber;
    }

    /**
     * Aceita "(21) 99999-9999", "21999999999", "+55 21 99999-9999"...
     */
    public static Phone of(String raw) {

        if (raw == null || raw.isBlank()) {
            throw new BusinessStoreException("O telefone é obrigatório");
        }

        String digits = TextNormalizer.onlyDigts(raw);

        // Remove o DDI caso já tenha sido enviado com +55
        if (digits.length() > 11 && digits.startsWith(COUNTRY_CODE)) {
            digits = digits.substring(2);
        }

        if (!DDD_AND_NUMBER.matcher(digits).matches()) {
            throw new BusinessStoreException("Telefone inválido. Informe o DDD + número.");
        }

        String areaCode = digits.substring(0, 2);
        String localNumber = digits.substring(2);

        // Celulares com 9 digitos devem começar com 9
        if (localNumber.length() == 9 && localNumber.charAt(0) != '9') {
            throw new BusinessStoreException("Telefone inválido. Número de celular deve começar com 9");
        }

        // Bloqueia números com sequências repetidas
        if (localNumber.chars().distinct().count() == 1) {
            throw new BusinessStoreException("Número de telefone inválido");
        }

        return new Phone(areaCode, localNumber);
    }

    // Quando telefone for opcional
    public static Phone ofNullable(String raw) {
        return raw == null || raw.isBlank() ? null : of(raw);
    }

    public boolean isMobile() {
        return localNumber.length() == 9;
    }

    public String getE164() {
        return "+" + COUNTRY_CODE + areaCode + localNumber;
    }

    public String formatted() {
        int split = localNumber.length() - 4;
        return "(" + areaCode + ") " + localNumber.substring(0, split) + "-" + localNumber.substring(split);
    }

    public String getAreaCode() {
        return areaCode;
    }

    public String getLocalNumber() {
        return localNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Phone other)) return false;
        return areaCode.equals(other.areaCode) && localNumber.equals(other.localNumber);
    }

    @Override
    public int hashCode() {
        return 31 * areaCode.hashCode() + localNumber.hashCode();
    }

    @Override
    public String toString() {
        return getE164();
    }
}
