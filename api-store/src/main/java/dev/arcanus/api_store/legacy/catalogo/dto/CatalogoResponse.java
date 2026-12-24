package dev.arcanus.api_store.legacy.catalogo.dto;

import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CatalogoResponse(
        UUID id,
        String nome,
        UUID fabricanteId,
        String fabricanteNome,
        LocalDate validadeInicio,
        LocalDate validadeFim,
        BigDecimal comissao,
        int minimoPecas,
        int prazoConfirmacaoHoras,
        int prazoEstoqueHoras,
        int prazoPagamentoHoras,
        CatalogoStatus status,
        Instant criadoEm) {

    public static CatalogoResponse de(Catalogo catalogo) {
        return new CatalogoResponse(
                catalogo.getId(),
                catalogo.getNome(),
                catalogo.getFabricante().getId(),
                catalogo.getFabricante().getNome(),
                catalogo.getValidadeInicio(),
                catalogo.getValidadeFim(),
                catalogo.getComissao(),
                catalogo.getMinimoPecas(),
                catalogo.getPrazoConfirmacaoHoras(),
                catalogo.getPrazoEstoqueHoras(),
                catalogo.getPrazoPagamentoHoras(),
                catalogo.getStatus(),
                catalogo.getCriadoEm());
    }
}
