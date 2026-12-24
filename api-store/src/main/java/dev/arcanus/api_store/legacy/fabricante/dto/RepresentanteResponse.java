package dev.arcanus.api_store.legacy.fabricante.dto;

import dev.arcanus.api_store.legacy.fabricante.entity.Representante;

import java.util.UUID;

public record RepresentanteResponse(UUID id, String nome, String telefone) {

    public static RepresentanteResponse de(Representante representante) {
        return new RepresentanteResponse(
                representante.getId(),
                representante.getNome(),
                representante.getTelefone());
    }
}
