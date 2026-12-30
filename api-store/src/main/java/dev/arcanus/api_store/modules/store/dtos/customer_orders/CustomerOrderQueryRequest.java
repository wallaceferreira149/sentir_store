package dev.arcanus.api_store.modules.store.dtos.customer_orders;

import dev.arcanus.api_store.modules.store.value_objects.OrderItemStatus;
import dev.arcanus.api_store.modules.store.value_objects.PaymentStatus;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

public record CustomerOrderQueryRequest(
        @Min(value = 0, message = "o valor da página não pode ser negativo")
        Integer page,

        @Positive(message = "o tamanho da página deve ser um número positivo")
        @Max(value = PAGE_SIZE_MAX, message = "o máximo de items por página é 50")
        Integer pageSize,

        @Pattern(
                regexp = "^(orderAt|code|customerName)$",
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
        List<OrderItemStatus> itemsStatus,

        @Size(max = 20, message = "muitos filtros de status de pagamento")
        List<PaymentStatus> paymentStatus,

        @Positive(message = "o ID do catalogo deve ser positivo")
        Long catalogId,

        @Positive(message = "o ID do fabricante deve ser positivo")
        Long manufacturerId,

        Boolean overdueOnly,

        Boolean hideFinished,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate orderedFrom,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate orderedTo
) {
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final String DEFAULT_SORT_BY = "orderAt";
    public static final String DEFAULT_SORT_DIR = "desc";
    public static final int PAGE_SIZE_MAX = 50;

    public CustomerOrderQueryRequest {
        page = page == null ? DEFAULT_PAGE : page;
        pageSize = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
        sortBy = (sortBy == null || sortBy.isBlank()) ? DEFAULT_SORT_BY : sortBy.trim();
        sortDir = (sortDir == null || sortDir.isBlank()) ? DEFAULT_SORT_DIR : sortDir.trim().toLowerCase();
        search = (search == null || search.isBlank()) ? null : search.trim();
        itemsStatus = itemsStatus == null ? List.of() : List.copyOf(itemsStatus);
        paymentStatus = paymentStatus == null ? List.of() : List.copyOf(paymentStatus);
        overdueOnly = overdueOnly != null && overdueOnly;
        hideFinished = hideFinished == null || hideFinished;
    }

    @AssertTrue(message = "a data inicial não pode ser posterior à final")
    public boolean isDateRangeValid() {
        return orderedFrom == null || orderedTo == null || !orderedFrom.isAfter(orderedTo);
    }


}
