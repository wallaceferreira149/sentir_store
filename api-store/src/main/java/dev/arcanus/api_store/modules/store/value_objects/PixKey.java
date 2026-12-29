package dev.arcanus.api_store.modules.store.value_objects;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Chave Pix no formato canônico do DICT.
 */
@Embeddable
public record PixKey(
        @Column(name = "key_value", nullable = false, length = MAX_LENGTH)
        String value,
        @Enumerated(EnumType.STRING)
        @Column(name = "key_type", nullable = false, length = 10)
        Type type) {

    public enum Type { CPF, CNPJ, EMAIL, PHONE, EVP }

    public static final int MAX_LENGTH = 77;

    private static final Pattern EMAIL = Pattern.compile(
            "^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$");

    private static final Pattern EVP = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");

    private static final Pattern PHONE = Pattern.compile(
            "^\\+55[1-9]{2}9[0-9]{8}$");

    private static final Pattern CPF = Pattern.compile("^\\d{11}$");

    private static final Pattern CNPJ = Pattern.compile("^[0-9A-Z]{12}\\d{2}$");

    private static final int[] CNPJ_WEIGHTS_1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] CNPJ_WEIGHTS_2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public PixKey {
        if (value == null || type == null) {
            throw invalid();
        }
        boolean valid = value.length() <= MAX_LENGTH && switch (type) {
            case CPF -> CPF.matcher(value).matches() && validCpf(value);
            case CNPJ -> CNPJ.matcher(value).matches() && validCnpj(value);
            case EMAIL -> EMAIL.matcher(value).matches();
            case PHONE -> PHONE.matcher(value).matches();
            case EVP -> EVP.matcher(value).matches();
        };
        if (!valid) {
            throw invalid();
        }
    }

    public static PixKey parse(String input) {
        if (input == null || input.isBlank()) {
            throw new BusinessStoreException("Informe uma chave Pix");
        }

        String raw = input.strip();
        if (raw.length() > MAX_LENGTH) {
            throw new BusinessStoreException(
                    "A chave Pix deve ter no máximo " + MAX_LENGTH + " caracteres");
        }

        if (raw.contains("@")) {
            return email(raw);
        }
        if (EVP.matcher(raw.toLowerCase(Locale.ROOT)).matches()) {
            return new PixKey(raw.toLowerCase(Locale.ROOT), Type.EVP);
        }
        if (raw.startsWith("+")) {
            return phone(raw);
        }

        String document = raw.replaceAll("[.\\-/\\s]", "");

        if (CPF.matcher(document).matches()) {
            return cpf(document);
        }
        if (CNPJ.matcher(document.toUpperCase(Locale.ROOT)).matches()) {
            return cnpj(document.toUpperCase(Locale.ROOT));
        }
        if (document.matches("55[1-9]{2}9\\d{8}")) {
            return phone("+" + document);
        }

        throw invalid();
    }

    /** Aceita nulo/vazio e devolve null; caso contrário, devolve o valor canônico. */
    public static String normalizeOrNull(String input) {
        return input == null || input.isBlank() ? null : parse(input).value();
    }

    private static PixKey email(String raw) {
        String email = raw.toLowerCase(Locale.ROOT);
        if (email.length() > MAX_LENGTH || !EMAIL.matcher(email).matches()) {
            throw new BusinessStoreException("E-mail inválido para chave Pix");
        }
        return new PixKey(email, Type.EMAIL);
    }

    private static PixKey phone(String raw) {
        String phone = raw.replaceAll("[\\s()\\-]", "");
        if (!PHONE.matcher(phone).matches()) {
            throw new BusinessStoreException(
                    "Telefone inválido para chave Pix. Use o formato +55DDD9XXXXXXXX");
        }
        return new PixKey(phone, Type.PHONE);
    }

    private static PixKey cpf(String cpf) {
        if (!validCpf(cpf)) {
            throw new BusinessStoreException("CPF inválido para chave Pix");
        }
        return new PixKey(cpf, Type.CPF);
    }

    private static PixKey cnpj(String cnpj) {
        if (!validCnpj(cnpj)) {
            throw new BusinessStoreException("CNPJ inválido para chave Pix");
        }
        return new PixKey(cnpj, Type.CNPJ);
    }

    private static boolean validCpf(String cpf) {
        if (cpf.chars().distinct().count() == 1) {
            return false;
        }
        int first = cpfDigit(cpf, 9, 10);
        if (Character.getNumericValue(cpf.charAt(9)) != first) {
            return false;
        }
        int second = cpfDigit(cpf, 10, 11);
        return Character.getNumericValue(cpf.charAt(10)) == second;
    }

    private static int cpfDigit(String cpf, int length, int weightStart) {
        int sum = 0;
        for (int i = 0; i < length; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (weightStart - i);
        }
        int digit = 11 - (sum % 11);
        return digit >= 10 ? 0 : digit;
    }

    private static boolean validCnpj(String cnpj) {
        if (cnpj.chars().distinct().count() == 1) {
            return false;
        }
        if (cnpjDigit(cnpj, CNPJ_WEIGHTS_1) != Character.getNumericValue(cnpj.charAt(12))) {
            return false;
        }
        return cnpjDigit(cnpj, CNPJ_WEIGHTS_2) == Character.getNumericValue(cnpj.charAt(13));
    }

    private static int cnpjDigit(String cnpj, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            // CNPJ alfanumérico: valor do caractere = ASCII - 48
            sum += (Character.toUpperCase(cnpj.charAt(i)) - 48) * weights[i];
        }
        int rest = sum % 11;
        return rest < 2 ? 0 : 11 - rest;
    }

    private static BusinessStoreException invalid() {
        return new BusinessStoreException(
                "Chave Pix inválida. Informe CPF, CNPJ, e-mail, celular com +55 ou chave aleatória");
    }
}