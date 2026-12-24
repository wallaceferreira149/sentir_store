package dev.arcanus.api_store.legacy.loja.dto;

import dev.arcanus.api_store.modules.store.entities.Loja;

import java.time.Instant;
import java.util.UUID;

public record LojaResponse(
        UUID id,
        String nome,
        String cnpj,
        String endereco,
        String telefone,
        String chavePix,
        Instant criadoEm) {

    public static LojaResponse de(Loja loja) {
        return new LojaResponse(
                loja.getId(),
                loja.getNome(),
                loja.getCnpj(),
                loja.getEndereco(),
                loja.getTelefone(),
                loja.getChavePix(),
                loja.getCriadoEm());
    }
}
