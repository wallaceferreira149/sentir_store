package dev.arcanus.api_store.modules.store.copyboard;


import dev.arcanus.api_store.modules.store.entities.Catalog;
import dev.arcanus.api_store.modules.store.entities.Customer;
import dev.arcanus.api_store.modules.store.entities.CustomerOrder;
import dev.arcanus.api_store.modules.store.entities.CustomerOrderItem;
import dev.arcanus.api_store.modules.store.entities.Product;
import dev.arcanus.api_store.modules.store.value_objects.OrderItemStatus;
import dev.arcanus.api_store.modules.store.value_objects.PaymentStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
/*
2. CustomerOrderSpecification.java
Pontos importantes para prestar atenção enquanto digita:
- Spring Data JPA 4.0 (do seu Spring Boot 4.2.0): Specification.where(null) não é mais permitido. Use Specification.unrestricted() como ponto de partida.
- Filtros em CustomerOrderItem (catalogId, manufacturerId, itemstatus): se você usar root.join("items"), um pedido com 3 itens do mesmo catálogo aparece 3 vezes e quebra o Page. Usando query.subquery(Long.class) + cb.exists(subquery), o SQL filtra os pedidos que possuem pelo menos um item correspondente, sem duplicar linhas.
 */
public final class CustomerOrderSpecification {

    private CustomerOrderSpecification() {}

    public static Specification<CustomerOrder> belongsToStore(Long storeId) {
        return (root, query, cb) -> cb.equal(root.get("store").get("id"), storeId);
    }

    public static Specification<CustomerOrder> search(String search) {
        if (search == null || search.isBlank()) {
            return Specification.unrestricted();
        }
        String pattern = "%" + search.trim().toLowerCase() + "%";
        return (root, query, cb) -> {
            Join<CustomerOrder, Customer> customer = root.join("customer");
            return cb.or(
                    cb.like(cb.lower(root.get("code")), pattern),
                    cb.like(cb.lower(customer.get("name")), pattern)
            );
        };
    }

    public static Specification<CustomerOrder> hasPaymentStatusIn(List<PaymentStatus> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> root.get("paymentStatus").in(statuses);
    }

    public static Specification<CustomerOrder> orderedBetween(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Predicate predicate = cb.conjunction();
            if (from != null) {
                Instant start = from.atStartOfDay(ZoneOffset.UTC).toInstant();
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("orderAt"), start));
            }
            if (to != null) {
                Instant endExclusive = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
                predicate = cb.and(predicate, cb.lessThan(root.get("orderAt"), endExclusive));
            }
            return predicate;
        };
    }

    // Filtra pedidos que tenham pelo menos 1 item de um catálogo específico
    public static Specification<CustomerOrder> hasItemInCatalog(Long catalogId) {
        if (catalogId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<CustomerOrderItem> item = sub.from(CustomerOrderItem.class);
            Join<CustomerOrderItem, Product> product = item.join("product");
            sub.select(cb.literal(1L))
                    .where(
                            cb.equal(item.get("order"), root),
                            cb.equal(product.get("catalog").get("id"), catalogId)
                    );
            return cb.exists(sub);
        };
    }

    // Filtra pedidos que tenham pelo menos 1 item de um fabricante específico
    // Caminho: CustomerOrderItem -> product -> catalog -> manufacturer -> id
    public static Specification<CustomerOrder> hasItemFromManufacturer(Long manufacturerId) {
        if (manufacturerId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<CustomerOrderItem> item = sub.from(CustomerOrderItem.class);
            Join<CustomerOrderItem, Product> product = item.join("product");
            Join<Product, Catalog> catalog = product.join("catalog");
            sub.select(cb.literal(1L))
                    .where(
                            cb.equal(item.get("order"), root),
                            cb.equal(catalog.get("manufacturer").get("id"), manufacturerId)
                    );
            return cb.exists(sub);
        };
    }

    // Filtra pedidos que tenham pelo menos 1 item com algum dos status informados (ex: DRAFT)
    public static Specification<CustomerOrder> hasItemWithStatusIn(List<OrderItemStatus> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<CustomerOrderItem> item = sub.from(CustomerOrderItem.class);
            sub.select(cb.literal(1L))
                    .where(
                            cb.equal(item.get("order"), root),
                            item.get("status").in(statuses)
                    );
            return cb.exists(sub);
        };
    }

    // Opcional: oculta pedidos onde todos os itens já foram entregues/cancelados/devolvidos
    // (ou seja, exige que exista ao menos 1 item ainda ativo/não finalizado)
    public static Specification<CustomerOrder> hideFinished(Boolean hideFinished) {
        if (!Boolean.TRUE.equals(hideFinished)) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<CustomerOrderItem> item = sub.from(CustomerOrderItem.class);
            sub.select(cb.literal(1L))
                    .where(
                            cb.equal(item.get("order"), root),
                            cb.not(item.get("status").in(
                                    OrderItemStatus.DELIVERED,
                                    OrderItemStatus.CANCELLED,
                                    OrderItemStatus.RETURNED
                            ))
                    );
            return cb.exists(sub);
        };
    }

    // Opcional: pedidos com pelo menos 1 item atrasado (promisedAt < agora e não entregue/cancelado)
    public static Specification<CustomerOrder> overdueOnly(Boolean overdueOnly, Instant now) {
        if (!Boolean.TRUE.equals(overdueOnly)) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<CustomerOrderItem> item = sub.from(CustomerOrderItem.class);
            sub.select(cb.literal(1L))
                    .where(
                            cb.equal(item.get("order"), root),
                            cb.lessThan(item.get("promisedAt"), now),
                            cb.not(item.get("status").in(
                                    OrderItemStatus.DELIVERED,
                                    OrderItemStatus.CANCELLED,
                                    OrderItemStatus.RETURNED
                            ))
                    );
            return cb.exists(sub);
        };
    }
}