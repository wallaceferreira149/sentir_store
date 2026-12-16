package dev.arcanus.api_store.lead.dto;

import dev.arcanus.api_store.cliente.Telefone;
import dev.arcanus.api_store.lead.entity.Lead;

import java.time.Instant;
import java.util.UUID;

public record LeadResponse(
        UUID id,
        String nome,
        String telefone,
        String cidade,
        Instant consentimentoEm,
        String origem,
        Instant criadoEm) {

    public static LeadResponse de(Lead lead) {
        return new LeadResponse(
                lead.getId(),
                lead.getNome(),
                Telefone.formatar(lead.getTelefone()),
                lead.getCidade(),
                lead.getConsentimentoEm(),
                lead.getOrigem(),
                lead.getCriadoEm());
    }
}
