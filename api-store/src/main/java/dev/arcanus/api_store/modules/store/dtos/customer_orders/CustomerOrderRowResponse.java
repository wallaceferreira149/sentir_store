package dev.arcanus.api_store.modules.store.dtos.customer_orders;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record CustomerOrderRowResponse(
        Long id,
        String code,
        String manufacturerName,
        String catalogName,
        CustomerSummaryResponse customer,
        String channel,
        Instant orderedAt,
        String notes,
        Integer itemsCount,
        Integer totalQuantity,
        Map<String, Integer> statusSummary,
        Instant nextPromisedAt,
        Long totalPriceCents,
        Long freightPriceCents,
        Long payableTotalCents,
        Long amountDueCents,
        Long amountPaidCents,
        Long outstandingBalanceCents,
        String paymentStatus,
        Long profitCents,
        List<CustomerOrderItemRowResponse> items
) {
}
