package dev.arcanus.api_store.modules.store.use_cases;

import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderPageResponse;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderQueryRequest;
import dev.arcanus.api_store.modules.store.repositories.CustomerOrderRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerOrderDataTableUseCase {

    private final CustomerOrderRepository repository;

    public CustomerOrderDataTableUseCase(CustomerOrderRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CustomerOrderPageResponse execute(Long storeId, CustomerOrderQueryRequest query) {
        // TODO: storeid tem que vir do usuário autenticado e nao do frontend

        int page = query.page() != null && query.page() >= 0 ? query.page() : 0;
        int pageSize = query.pageSize() != null && query.pageSize() >= 0 ? query.pageSize() : 20;

        Sort sort = Sort.by(Sort.Direction.fromString(query.sortDir()), query.sortBy());
        Pageable pageable = PageRequest.of(page, pageSize, sort);


    }

}
