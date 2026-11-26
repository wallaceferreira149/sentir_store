package dev.arcanus.api_store.publico.dto;

import dev.arcanus.api_store.catalogo.entity.TipoArquivo;

public record ArquivoPublicoResponse(TipoArquivo tipo, String mime, String url) {
}
