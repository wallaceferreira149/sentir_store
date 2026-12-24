package dev.arcanus.api_store.legacy.catalogo.dto;

import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoArquivo;
import dev.arcanus.api_store.legacy.catalogo.entity.TipoArquivo;

import java.util.UUID;

public record ArquivoCatalogoResponse(
        UUID id,
        TipoArquivo tipo,
        String mime,
        long tamanho,
        String url) {

    public static ArquivoCatalogoResponse de(CatalogoArquivo arquivo, String url) {
        return new ArquivoCatalogoResponse(
                arquivo.getId(),
                arquivo.getTipo(),
                arquivo.getMime(),
                arquivo.getTamanho(),
                url);
    }
}
