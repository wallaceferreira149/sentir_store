package dev.arcanus.api_store.legacy.cliente.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Detalhe da cliente. {@code codigoAcesso} só vem preenchido na criação ou reemissão.
 */
public record ClienteDetalheResponse(
        UUID id,
        String nome,
        String telefone,
        boolean ativo,
        Instant consentimentoEm,
        Instant criadoEm,
        List<EnderecoResponse> enderecos,
        String codigoAcesso) {
}
