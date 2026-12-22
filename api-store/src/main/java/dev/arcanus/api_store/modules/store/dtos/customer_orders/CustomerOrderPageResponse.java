package dev.arcanus.api_store.modules.store.dtos.customer_orders;

import java.util.List;

public record CustomerOrderPageResponse(
        List<CustomerOrderRowResponse> content,
        Integer number,
        Integer size,
        Long totalElements,
        Integer totalPages
) {
}
