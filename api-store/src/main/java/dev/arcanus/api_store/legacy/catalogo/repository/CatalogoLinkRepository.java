package dev.arcanus.api_store.legacy.catalogo.repository;

import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CatalogoLinkRepository extends JpaRepository<CatalogoLink, UUID> {

    Optional<CatalogoLink> findByTokenHashAndAtivoTrue(String tokenHash);

    Optional<CatalogoLink> findFirstByCatalogoIdAndAtivoTrueOrderByCriadoEmDesc(UUID catalogoId);
}
