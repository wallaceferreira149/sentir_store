package dev.arcanus.api_store.modules.store.use_cases;

import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderPageResponse;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderQueryRequest;
import dev.arcanus.api_store.modules.store.repositories.CustomerOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerOrderDataTableUseCase {

    private static final CustomerOrderRepository repository;

    public CustomerOrderDataTableUseCase(CustomerOrderRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CustomerOrderPageResponse execute(Long storeId, CustomerOrderQueryRequest query) {
        // TODO: storeid tem que vir do usuário autenticado e nao do frontend

    }

}
