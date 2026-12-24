package dev.arcanus.api_store.legacy.fabricante.repository;

import dev.arcanus.api_store.legacy.fabricante.entity.Fabricante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FabricanteRepository extends JpaRepository<Fabricante, UUID> {

    List<Fabricante> findByLojaIdOrderByNomeAsc(UUID lojaId);

    Optional<Fabricante> findByIdAndLojaId(UUID id, UUID lojaId);

    boolean existsByLojaIdAndNomeIgnoreCase(UUID lojaId, String nome);
}
