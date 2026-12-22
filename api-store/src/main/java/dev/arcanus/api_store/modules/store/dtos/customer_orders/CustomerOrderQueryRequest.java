package dev.arcanus.api_store.modules.store.dtos.customer_orders;

import dev.arcanus.api_store.modules.store.value_objects.CustomerOrderChannel;
import dev.arcanus.api_store.modules.store.value_objects.OrderItemStatus;
import dev.arcanus.api_store.modules.store.value_objects.PaymentStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CustomerOrderQueryRequest(
        @Min(value = 0, message = "o valor da página não pode ser negativo")
        Integer page,
        @Positive(message = "o tamanho da página deve ser um número positivo")
        @Max(value = 50, message = "o máximo de items por página é 50")
        Integer pageSize,
        @Pattern(
                regexp = "^(orderAt|code|customerName|totalPriceCents|outstandingBalanceCents|nextPromisedAt|profitCents)$",
                message = "campo de ordenação inválido"
        )
        String sortBy,
        @Pattern(
                regexp = "(?i)asc|desc",
                message = "a direção de ordenação deve ser asc ou desc"
        )
        String sortDir,
        @Size(max = 120, message = "termo de busca muito longo")
        String search,
        @Size(max = 20, message = "muitos filtros de status de items")
        List<OrderItemStatus> itemstatus,
        @Size(max = 20, message = "muitos filtros de status de pagamento")
        List<PaymentStatus> paymentStatus,
        @Size(max = 5, message = "muitos filtros de canal de vendas")
        List<CustomerOrderChannel> channel,
        @Positive(message = "o ID do catalogo deve ser positivo")
        Long catalogId,
        Boolean overdueOnly,
        Boolean hideFinished,
        LocalDate orderedFrom,
        LocalDate orderedTo
) {
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final String DEFAULT_SORT_BY = "orderAt";
    public static final String DEFAULT_SORT_DIR = "desc";

    public CustomerOrderQueryRequest {
        page = page == null ? DEFAULT_PAGE : page;
        pageSize = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
        sortBy = (sortBy == null || sortBy.isBlank()) ? DEFAULT_SORT_BY : sortBy.trim();
        sortDir = (sortDir == null || sortDir.isBlank()) ? DEFAULT_SORT_DIR : sortDir.trim().toLowerCase();
        search = (search == null || search.isBlank()) ? null : search.trim();
        itemstatus = itemstatus == null ? List.of() : List.copyOf(itemstatus);
        paymentStatus = paymentStatus == null ? List.of() : List.copyOf(paymentStatus);
        channel = channel == null ? List.of() : List.copyOf(channel);
        overdueOnly = false;
        hideFinished = true;
    }

    public CustomerOrderQueryRequest() {
        this(
                DEFAULT_PAGE,
                DEFAULT_PAGE_SIZE,
                DEFAULT_SORT_BY,
                DEFAULT_SORT_DIR,
                null,
                List.of(),
                List.of(),
                List.of(),
                null,
                null,
                null
        );
    }


}
