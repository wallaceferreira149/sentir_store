package dev.arcanus.api_store.legacy.lead.repository;

import dev.arcanus.api_store.legacy.lead.entity.Lead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

public interface LeadRepository extends JpaRepository<Lead, UUID> {

    Page<Lead> findByLojaIdOrderByCriadoEmDesc(UUID lojaId, Pageable pageable);

    Page<Lead> findByLojaIdAndNomeContainingIgnoreCaseOrderByCriadoEmDesc(
            UUID lojaId, String nome, Pageable pageable);

    boolean existsByLojaIdAndTelefoneAndCriadoEmAfter(UUID lojaId, String telefone, Instant limite);
}
