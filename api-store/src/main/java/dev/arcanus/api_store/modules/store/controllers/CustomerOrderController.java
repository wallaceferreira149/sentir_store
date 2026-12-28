package dev.arcanus.api_store.modules.store.controllers;

import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderPageResponse;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderQueryRequest;
import dev.arcanus.api_store.modules.store.use_cases.CustomerOrderDataTableUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customer-orders")
public class CustomerOrderController {

    private final CustomerOrderDataTableUseCase listToDataTableUseCase;

    public CustomerOrderController(CustomerOrderDataTableUseCase listToDataTableUseCase) {
        this.listToDataTableUseCase = listToDataTableUseCase;
    }

    @GetMapping
    public ResponseEntity<CustomerOrderPageResponse> listToDataTable(@Valid CustomerOrderQueryRequest queryRequest) {
        var storeId = 1L; // TODO: alterar no modulo de autenticação
        return ResponseEntity.ok(listToDataTableUseCase.execute(storeId, queryRequest));
    }
}
