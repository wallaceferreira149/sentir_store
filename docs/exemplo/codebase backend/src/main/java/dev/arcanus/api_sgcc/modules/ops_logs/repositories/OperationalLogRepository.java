package dev.arcanus.api_sgcc.modules.ops_logs.repositories;

import dev.arcanus.api_sgcc.modules.ops_logs.value_objects.Cursor;
import dev.arcanus.api_sgcc.modules.ops_logs.entities.OperationalLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Set;

@Repository
public interface OperationalLogRepository extends JpaRepository<OperationalLog, Long>, JpaSpecificationExecutor<OperationalLog> {

    @Query("SELECT o FROM OperationalLog o WHERE o.id > :cursorId AND o.createdAt > :cursorCreatedAt ORDER BY o.createdAt DESC")
    Page<OperationalLog> findAfter(
        @Param("cursorId") Long cursorId,
        @Param("cursorCreatedAt") Instant cursorCreatedAt,
        Pageable pageable);

    @Query("SELECT o FROM OperationalLog o ORDER BY o.createdAt DESC")
    Page<OperationalLog> findFirstByOrderByCreatedAtDesc(Pageable pageable);
}
