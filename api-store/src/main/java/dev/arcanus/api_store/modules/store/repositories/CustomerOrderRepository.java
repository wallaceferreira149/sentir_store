package dev.arcanus.api_store.modules.store.repositories;

import dev.arcanus.api_store.modules.store.entities.CustomerOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long>, JpaSpecificationExecutor<CustomerOrder> {

    @Override
    @EntityGraph(attributePaths = {"customer", "catalog", "catalog.manufacturer"})
    Page<CustomerOrder> findAll(Specification<CustomerOrder> spec, Pageable pageable);

    Page<CustomerOrder> findByStoreId(Long storeId, Pageable pageable);

    Optional<CustomerOrder> findByIdAndStoreId(Long id, Long storeId);

    Page<CustomerOrder> findByStoreIdAndCodeContainingIgnoreCase(Long storeId, String code, Pageable pageable);
}
