package dev.arcanus.api_store.legacy.catalogo.repository;

import dev.arcanus.api_store.legacy.catalogo.entity.Catalogo;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogoRepository extends JpaRepository<Catalogo, UUID> {

    Page<Catalogo> findByLojaId(UUID lojaId, Pageable pageable);

    Page<Catalogo> findByLojaIdAndStatus(UUID lojaId, CatalogoStatus status, Pageable pageable);

    Optional<Catalogo> findByIdAndLojaId(UUID id, UUID lojaId);

    List<Catalogo> findByFabricanteIdAndStatus(UUID fabricanteId, CatalogoStatus status);
}
