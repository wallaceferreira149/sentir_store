package dev.arcanus.api_store.legacy.publico.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CatalogoPublicoResponse(
        UUID id,
        String nome,
        String fabricante,
        LocalDate validadeInicio,
        LocalDate validadeFim,
        String status,
        boolean aceitaSelecao,
        List<ArquivoPublicoResponse> arquivos,
        List<PecaPublicaResponse> pecas) {
}
