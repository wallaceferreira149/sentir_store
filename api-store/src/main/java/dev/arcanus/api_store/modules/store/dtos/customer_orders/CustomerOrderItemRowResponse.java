package dev.arcanus.api_store.modules.store.dtos.customer_orders;

import java.time.Instant;

public record CustomerOrderItemRowResponse(
        Long id,
        Long productId,
        String productCode,
        String productName,
        Long catalogId,
        String catalogName,
        String manufacturerName,
        Long manufacturerId,
        String photoUrl,
        String color,
        String size,
        Integer quantity,
        Long unitPriceCents,
        Long discountCents,
        Long totalPriceCents,
        Long freightPriceCents,
        String status,
        String notes,
        Instant confirmedAt,
        Instant promisedAt,
        Instant deliveredAt
) {
}
