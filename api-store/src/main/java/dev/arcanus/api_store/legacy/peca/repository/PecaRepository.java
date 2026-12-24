package dev.arcanus.api_store.legacy.peca.repository;

import dev.arcanus.api_store.legacy.peca.entity.Peca;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PecaRepository extends JpaRepository<Peca, UUID> {

    Page<Peca> findByCatalogoId(UUID catalogoId, Pageable pageable);

    Page<Peca> findByCatalogoIdAndCodigoContainingIgnoreCase(UUID catalogoId, String codigo, Pageable pageable);

    Optional<Peca> findByIdAndCatalogoId(UUID id, UUID catalogoId);

    Optional<Peca> findByIdAndCatalogoLojaId(UUID id, UUID lojaId);

    Optional<Peca> findByCatalogoIdAndCodigoIgnoreCaseAndCorIgnoreCaseAndTamanhoIgnoreCase(
            UUID catalogoId, String codigo, String cor, String tamanho);
}
