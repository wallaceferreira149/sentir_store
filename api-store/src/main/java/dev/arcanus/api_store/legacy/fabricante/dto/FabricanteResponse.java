package dev.arcanus.api_store.legacy.fabricante.dto;

import dev.arcanus.api_store.legacy.fabricante.entity.Fabricante;

import java.util.UUID;

public record FabricanteResponse(UUID id, String nome, String contato, int minimoPadrao) {

    public static FabricanteResponse de(Fabricante fabricante) {
        return new FabricanteResponse(
                fabricante.getId(),
                fabricante.getNome(),
                fabricante.getContato(),
                fabricante.getMinimoPadrao());
    }
}
