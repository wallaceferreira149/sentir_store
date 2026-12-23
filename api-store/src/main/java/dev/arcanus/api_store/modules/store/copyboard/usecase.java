package dev.arcanus.api_store.modules.store.copyboard;

package dev.arcanus.api_store.modules.store.use_cases;

import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderItemRowResponse;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderPageResponse;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderQueryRequest;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerOrderRowResponse;
import dev.arcanus.api_store.modules.store.dtos.customer_orders.CustomerSummaryResponse;
import dev.arcanus.api_store.modules.store.entities.CustomerOrder;
import dev.arcanus.api_store.modules.store.entities.CustomerOrderItem;
import dev.arcanus.api_store.modules.store.repositories.CustomerOrderRepository;
import dev.arcanus.api_store.modules.store.specifications.CustomerOrderSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 3. CustomerOrderDataTableUseCase.java
 * Pontos importantes na hora de digitar o UseCase:
 * 1. Mapeamento de sortBy: o CustomerOrderQueryRequest aceita customerName (que na entidade é customer.name). Já campos calculados em memória (totalPriceCents, profitCents, etc.) não existem como coluna no banco — então você pode fazer um switch traduzindo os campos ordenáveis no banco e usando "orderAt" como fallback seguro.
 * 2. Montagem do CustomerOrderRowResponse: como você decidiu trazer todos os itens do pedido para o frontend poder filtrar/expandir, basta mapear order.getItems() para List<CustomerOrderItemRowResponse> e calcular statusSummary (contagem por status) e nextPromisedAt (menor promisedAt dos itens ativos) em memória.
 */

@Service
public class CustomerOrderDataTableUseCase {

    private final CustomerOrderRepository repository;

    public CustomerOrderDataTableUseCase(CustomerOrderRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CustomerOrderPageResponse execute(Long storeId, CustomerOrderQueryRequest query) {
        Pageable pageable = buildPageable(query);
        Specification<CustomerOrder> spec = buildSpecification(storeId, query);

        Page<CustomerOrder> page = repository.findAll(spec, pageable);

        List<CustomerOrderRowResponse> content = page.getContent().stream()
                .map(this::toRowResponse)
                .toList();

        return new CustomerOrderPageResponse(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    private Pageable buildPageable(CustomerOrderQueryRequest query) {
        Sort.Direction direction = Sort.Direction.fromString(query.sortDir());
        String sortProperty = switch (query.sortBy()) {
            case "code" -> "code";
            case "customerName" -> "customer.name";
            default -> "orderAt";
        };
        return PageRequest.of(query.page(), query.pageSize(), Sort.by(direction, sortProperty));
    }

    private Specification<CustomerOrder> buildSpecification(Long storeId, CustomerOrderQueryRequest query) {
        return Specification.unrestricted()
                .and(CustomerOrderSpecification.belongsToStore(storeId))
                .and(CustomerOrderSpecification.search(query.search()))
                .and(CustomerOrderSpecification.hasPaymentStatusIn(query.paymentStatus()))
                .and(CustomerOrderSpecification.orderedBetween(query.orderedFrom(), query.orderedTo()))
                .and(CustomerOrderSpecification.hasItemInCatalog(query.catalogId()))
                .and(CustomerOrderSpecification.hasItemFromManufacturer(query.manufacturerId()))
                .and(CustomerOrderSpecification.hasItemWithStatusIn(query.itemstatus()))
                .and(CustomerOrderSpecification.hideFinished(query.hideFinished()))
                .and(CustomerOrderSpecification.overdueOnly(query.overdueOnly(), Instant.now()));
    }

    private CustomerOrderRowResponse toRowResponse(CustomerOrder order) {
        var customer = order.getCustomer();
        var customerSummary = new CustomerSummaryResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhone()
        );

        List<CustomerOrderItem> orderItems = order.getItems();

        Map<String, Integer> statusSummary = orderItems.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getStatus().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        Instant nextPromisedAt = orderItems.stream()
                .filter(item -> !item.getStatus().isTerminal())
                .map(CustomerOrderItem::getPromisedAt)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElse(null);

        List<CustomerOrderItemRowResponse> itemRows = orderItems.stream()
                .map(this::toItemRowResponse)
                .toList();

        return new CustomerOrderRowResponse(
                order.getId(),
                order.getCode(),
                customerSummary,
                order.getChannel() != null ? order.getChannel().name() : null,
                order.getOrderAt(),
                order.getNotes(),
                orderItems.size(),
                order.totalQuantity(),
                statusSummary,
                nextPromisedAt,
                order.totalPrice().toCents(),
                order.totalFreight().toCents(),
                order.payableTotal().toCents(),
                order.amountDue().toCents(),
                order.amountPaid().toCents(),
                order.outstandingBalance().toCents(),
                order.getPaymentStatus().name(),
                order.totalProfit().toCents(),
                itemRows
        );
    }

    private CustomerOrderItemRowResponse toItemRowResponse(CustomerOrderItem item) {
        var product = item.getProduct();
        var catalog = product.getCatalog();
        return new CustomerOrderItemRowResponse(
                item.getId(),
                product.getId(),
                item.getProductCode(),
                product.getName(),
                catalog.getId(),
                catalog.getName(),
                product.getPhotoKey(),
                item.getColor(),
                item.getSize(),
                item.getQuantity(),
                item.getUnitPrice().toCents(),
                item.getDiscount().toCents(),
                item.getTotalPrice().toCents(),
                item.getFreightShare().toCents(),
                item.getStatus().name(),
                item.getNotes(),
                item.getConfirmedAt(),
                item.getPromisedAt(),
                item.getDeliveredAt()
        );
    }
}