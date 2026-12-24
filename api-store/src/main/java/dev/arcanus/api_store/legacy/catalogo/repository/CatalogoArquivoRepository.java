package dev.arcanus.api_store.legacy.catalogo.repository;

import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoArquivo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogoArquivoRepository extends JpaRepository<CatalogoArquivo, UUID> {

    List<CatalogoArquivo> findByCatalogoIdOrderByCriadoEmAsc(UUID catalogoId);

    Optional<CatalogoArquivo> findByIdAndCatalogoId(UUID id, UUID catalogoId);
}
