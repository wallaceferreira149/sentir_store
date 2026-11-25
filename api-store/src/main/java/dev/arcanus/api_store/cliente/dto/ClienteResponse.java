package dev.arcanus.api_store.cliente.dto;

import dev.arcanus.api_store.cliente.entity.Cliente;

import java.time.Instant;
import java.util.UUID;

public record ClienteResponse(
        UUID id,
        String nome,
        String telefone,
        boolean ativo,
        Instant consentimentoEm,
        Instant criadoEm) {

    public static ClienteResponse de(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.isAtivo(),
                cliente.getConsentimentoEm(),
                cliente.getCriadoEm());
    }
}
