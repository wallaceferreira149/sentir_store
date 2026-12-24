package dev.arcanus.api_store.legacy.categoria.repository;

import dev.arcanus.api_store.legacy.categoria.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {

    List<Categoria> findByLojaIdOrderByNomeAsc(UUID lojaId);

    Optional<Categoria> findByIdAndLojaId(UUID id, UUID lojaId);

    boolean existsByLojaIdAndNomeIgnoreCase(UUID lojaId, String nome);
}
