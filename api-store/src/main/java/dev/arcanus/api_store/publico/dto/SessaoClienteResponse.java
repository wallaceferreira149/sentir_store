package dev.arcanus.api_store.publico.dto;

import java.util.UUID;

public record SessaoClienteResponse(UUID clienteId, String nome, UUID lojaId) {
}
