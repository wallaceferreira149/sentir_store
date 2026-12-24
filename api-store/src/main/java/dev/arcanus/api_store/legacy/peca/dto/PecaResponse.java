package dev.arcanus.api_store.legacy.peca.dto;

import dev.arcanus.api_store.legacy.peca.entity.Peca;

import java.time.Instant;
import java.util.UUID;

public record PecaResponse(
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

    public static PecaResponse de(Peca peca, String fotoUrl) {
        return new PecaResponse(
                peca.getId(),
                peca.getCatalogo().getId(),
                peca.getCodigo(),
                peca.getCor(),
                peca.getTamanho(),
                peca.getCategoria().getId(),
                peca.getCategoria().getNome(),
                peca.getCusto(),
                fotoUrl,
                peca.getCriadoEm());
    }
}
