package dev.arcanus.api_store.auditoria.repository;

import dev.arcanus.api_store.auditoria.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditoriaRepository extends JpaRepository<Auditoria, UUID> {
}
