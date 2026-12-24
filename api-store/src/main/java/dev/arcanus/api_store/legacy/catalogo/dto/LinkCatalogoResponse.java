package dev.arcanus.api_store.legacy.catalogo.dto;

/**
 * Link do catálogo. O token só é devolvido no momento da geração.
 */
public record LinkCatalogoResponse(String url, String token) {
}
