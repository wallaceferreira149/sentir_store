package dev.arcanus.api_store.legacy.auditoria.repository;

import dev.arcanus.api_store.legacy.auditoria.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditoriaRepository extends JpaRepository<Auditoria, UUID> {
}
