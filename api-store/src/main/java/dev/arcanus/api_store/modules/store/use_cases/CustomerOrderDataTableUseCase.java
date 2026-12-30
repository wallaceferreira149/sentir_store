package dev.arcanus.api_store.modules.store.use_cases;

import dev.arcanus.api_store.modules.store.dtos.customer_orders.*;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomerOrderDataTableUseCase {

    private final CustomerOrderRepository repository;

    public CustomerOrderDataTableUseCase(CustomerOrderRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CustomerOrderPageResponse execute(Long storeId, CustomerOrderQueryRequest query) {
        // TODO: storeid tem que vir do usuário autenticado e nao do frontend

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
        int page = query.page() != null && query.page() >= 0 ? query.page() : 0;
        int pageSize = query.pageSize() != null && query.pageSize() >= 1 && query.pageSize() <= CustomerOrderQueryRequest.PAGE_SIZE_MAX
                ? query.pageSize()
                : CustomerOrderQueryRequest.DEFAULT_PAGE_SIZE;

        Sort.Direction direction = Sort.Direction.fromString(query.sortDir()); // Converte o texto "asc" ou "desc" no enum de direção do Spring
        String sortProperty = switch (query.sortBy()) {     // Traduz o nome recebido do frontend para a propriedade da entidade
            case "code" -> "code";
            case "customerName" -> "customer.name";
            default -> "orderAt";
        };
        return PageRequest.of(page, pageSize, Sort.by(direction, sortProperty) // ordenação principal
                .and(Sort.by(direction, "id"))); // DESEMPATE: ordena por id quando houver valores iguais
    }

    private Specification<CustomerOrder> buildSpecification(Long storeId, CustomerOrderQueryRequest query) {
        return Specification.<CustomerOrder>unrestricted()
                .and(CustomerOrderSpecification.belongsToStore(storeId))
                .and(CustomerOrderSpecification.search(query.search()))
                .and(CustomerOrderSpecification.hasPaymentStatusIn(query.paymentStatus()))
                .and(CustomerOrderSpecification.orderedBetween(query.orderedFrom(), query.orderedTo()))
                .and(CustomerOrderSpecification.hasItemInCatalog(query.catalogId()))
                .and(CustomerOrderSpecification.hasItemFromManufacturer(query.manufacturerId()))
                .and(CustomerOrderSpecification.hasItemWithStatusIn(query.itemsStatus()))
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

        List<CustomerOrderItemRowResponse> itemsRows = orderItems.stream()
                .map(this::toItemRowResponse)
                .toList();

        return new CustomerOrderRowResponse(
                order.getId(),
                order.getCode(),
                order.getManufacturer().getName(),
                order.getCatalog().getName(),
                customerSummary,
                order.getChannel() != null ? order.getChannel().name() : null,
                order.getOrderAt(),
                order.getNotes(),
                orderItems.size(),
                order.totalQuantity(),
                statusSummary,
                order.nextPromisedAt(),
                order.totalPrice().toCents(),
                order.totalFreight().toCents(),
                order.payableTotal().toCents(),
                order.amountDue().toCents(),
                order.amountPaid().toCents(),
                order.outstandingBalance().toCents(),
                order.getPaymentStatus().name(),
                order.totalProfit().toCents(),
                itemsRows
        );
    }

    private CustomerOrderItemRowResponse toItemRowResponse(CustomerOrderItem item) {
        var product = item.getProduct();
        var catalog = item.getCatalogItem().getCatalog();
        return new CustomerOrderItemRowResponse(
                item.getId(),
                product.getId(),
                item.getProductCode(),
                product.getName(),
                catalog.getId(),
                catalog.getName(),
                catalog.getManufacturer().getName(),
                catalog.getManufacturer().getId(),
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
