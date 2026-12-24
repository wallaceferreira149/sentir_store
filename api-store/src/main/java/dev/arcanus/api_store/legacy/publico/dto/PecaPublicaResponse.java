package dev.arcanus.api_store.legacy.publico.dto;

import java.util.UUID;

/**
 * Peça como a cliente vê: sem custo de fábrica, com o preço final já com comissão.
 */
public record PecaPublicaResponse(
        UUID id,
        String codigo,
        String cor,
        String tamanho,
        String categoria,
        Long precoCentavos,
        String fotoUrl) {
}
