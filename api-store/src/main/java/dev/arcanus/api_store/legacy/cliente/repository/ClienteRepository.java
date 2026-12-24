package dev.arcanus.api_store.legacy.cliente.repository;

import dev.arcanus.api_store.modules.store.entities.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    Page<Cliente> findByLojaId(UUID lojaId, Pageable pageable);

    Page<Cliente> findByLojaIdAndNomeContainingIgnoreCase(UUID lojaId, String nome, Pageable pageable);

    Optional<Cliente> findByIdAndLojaId(UUID id, UUID lojaId);

    Optional<Cliente> findByLojaIdAndTelefone(UUID lojaId, String telefone);

    boolean existsByLojaIdAndTelefone(UUID lojaId, String telefone);
}
