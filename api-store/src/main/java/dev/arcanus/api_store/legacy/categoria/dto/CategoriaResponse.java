package dev.arcanus.api_store.legacy.categoria.dto;

import dev.arcanus.api_store.legacy.categoria.entity.Categoria;

import java.util.UUID;

public record CategoriaResponse(UUID id, String nome, boolean ativo) {

    public static CategoriaResponse de(Categoria categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getNome(), categoria.isAtivo());
    }
}
