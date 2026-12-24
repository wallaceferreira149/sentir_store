package dev.arcanus.api_store.legacy.fabricante.repository;

import dev.arcanus.api_store.legacy.fabricante.entity.Representante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepresentanteRepository extends JpaRepository<Representante, UUID> {

    List<Representante> findByLojaIdAndFabricanteIdOrderByNomeAsc(UUID lojaId, UUID fabricanteId);

    Optional<Representante> findByIdAndLojaId(UUID id, UUID lojaId);
}
