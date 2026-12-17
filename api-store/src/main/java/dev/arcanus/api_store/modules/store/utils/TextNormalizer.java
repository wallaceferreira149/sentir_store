package dev.arcanus.api_store.modules.store.utils;

import dev.arcanus.api_store.domain.exceptions.BusinesStoreException;

import java.util.Locale;
import java.util.regex.Pattern;

public final class TextNormalizer {

    private static final Pattern EMAIL = Pattern.compile(
            "^[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)+$");

    private TextNormalizer() {}

    public static String requiredText(String text, String field, int maxLength) {
        if (text == null || text.isBlank()) {
            throw new BusinesStoreException(field + " é obrigatório");
        }
        return checkLength(collapse(text), field, maxLength);
    }

    public static String optionalText(String text, String field, int maxLength) {
        if (text == null || text.isBlank()) {
            return null;
        }

        return checkLength(collapse(text), field, maxLength);
    }

    public static String requiredUpperCase(String text, String field, int maxLength) {
        return requiredText(text, field, maxLength).toUpperCase(Locale.ROOT);
    }

    public static String requiredLowerCase(String text, String field, int maxLength) {
        return requiredText(text, field, maxLength).toLowerCase(Locale.ROOT);
    }

    public static String optionalLowerCase(String text, String field, int maxLength) {
        String normalized = optionalText(text, field, maxLength);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }

    public static String onlyDigts(String text) {
        return text == null ? null : text.replaceAll("\\D", "");
    }

    private static String collapse(String text) {
        return text.strip().replaceAll("\\s+", " ");
    }

    private static String checkLength(String normalized, String field, int maxLength) {
        if (normalized.length() > maxLength) {
            throw new BusinesStoreException(field + " não deve exceder " + maxLength + " caracteres");
        }
        return normalized;
    }

    public static int requirePositve(int num, String field) {
        if (num <= 0) {
            throw new BusinesStoreException(field + " deve ser maior que zero");
        }
        return num;
    }
}
