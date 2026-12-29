package dev.arcanus.api_store.modules.store.utils;

import dev.arcanus.api_store.domain.exceptions.BusinessStoreException;

import java.text.Normalizer;
import java.util.Locale;

public record SlugGenerator(
) {
    public static final int SLUG_MAX = 200;

    public static String from(String value) {
        if (value == null) {
            throw new BusinessStoreException("O slug da loja é obrigatório");
        }
        String slug = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (slug.length() > SLUG_MAX) {
            slug = slug.substring(0, SLUG_MAX).replaceAll("-$", "");
        }
        if (slug.isEmpty()) {
            throw new BusinessStoreException("O slug deve ter letras ou números");
        }
        return slug;
    }
}
