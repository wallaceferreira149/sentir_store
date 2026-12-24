package dev.arcanus.api_store.legacy.publico.dto;

import dev.arcanus.api_store.legacy.catalogo.entity.TipoArquivo;

public record ArquivoPublicoResponse(TipoArquivo tipo, String mime, String url) {
}
