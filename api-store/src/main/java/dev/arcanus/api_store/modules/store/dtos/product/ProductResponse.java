package dev.arcanus.api_store.modules.store.dtos.product;

import java.time.Instant;
import java.util.UUID;

// TODO: refatorar no modulo ADMIN
public record ProductResponse(
        UUID id,
        UUID catalogoId,
        String codigo,
        String cor,
        String tamanho,
        UUID categoriaId,
        String categoriaNome,
        Long custo,
        String fotoUrl,
        Instant criadoEm) {
}
