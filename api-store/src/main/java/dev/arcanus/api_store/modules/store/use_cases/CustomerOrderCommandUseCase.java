package dev.arcanus.api_store.modules.store.use_cases;

import dev.arcanus.api_store.modules.store.repositories.CustomerOrderRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerOrderCommandUseCase {

    private final CustomerOrderRepository repository;

    public CustomerOrderCommandUseCase(CustomerOrderRepository repository) {
        this.repository = repository;
    }

    // ---------- Criação de novo pedido ----------

}
