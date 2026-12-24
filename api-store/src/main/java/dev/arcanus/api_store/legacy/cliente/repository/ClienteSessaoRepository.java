package dev.arcanus.api_store.legacy.cliente.repository;

import dev.arcanus.api_store.legacy.cliente.entity.ClienteSessao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClienteSessaoRepository extends JpaRepository<ClienteSessao, UUID> {

    Optional<ClienteSessao> findByTokenHash(String tokenHash);

    void deleteByClienteId(UUID clienteId);
}
