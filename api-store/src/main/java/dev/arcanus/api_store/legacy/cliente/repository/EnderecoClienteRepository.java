package dev.arcanus.api_store.legacy.cliente.repository;

import dev.arcanus.api_store.legacy.cliente.entity.EnderecoCliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnderecoClienteRepository extends JpaRepository<EnderecoCliente, UUID> {

    List<EnderecoCliente> findByClienteIdOrderByPadraoDescCriadoEmAsc(UUID clienteId);

    List<EnderecoCliente> findByClienteId(UUID clienteId);

    Optional<EnderecoCliente> findByIdAndClienteId(UUID id, UUID clienteId);

    Optional<EnderecoCliente> findByClienteIdAndPadraoTrue(UUID clienteId);
}
