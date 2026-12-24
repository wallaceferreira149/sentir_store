package dev.arcanus.api_store.legacy.loja.repository;

import dev.arcanus.api_store.modules.store.entities.Loja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LojaRepository extends JpaRepository<Loja, UUID> {

    Optional<Loja> findFirstByOrderByCriadoEmAsc();
}
