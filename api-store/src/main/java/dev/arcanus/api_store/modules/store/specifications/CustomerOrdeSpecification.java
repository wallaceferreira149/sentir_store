package dev.arcanus.api_store.modules.store.specifications;

import dev.arcanus.api_store.modules.store.entities.Customer;
import dev.arcanus.api_store.modules.store.entities.CustomerOrder;
import dev.arcanus.api_store.modules.store.value_objects.PaymentStatus;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Locale;

public class CustomerOrdeSpecification {

    private CustomerOrdeSpecification() {}

    public static Specification<CustomerOrder> belongsToStore(Long storeId) {
        return (root, query, cb) -> cb.equal(root.get("store").get("id"), storeId);
    }

    public static Specification<CustomerOrder> search(String search) {
        if (search == null || search.isBlank()) {
            return Specification.unrestricted();
        }
        String pattern = "%" + search.strip().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) -> {
            Join<CustomerOrder, Customer> customer = root.join("customer");
            return cb.or(
                    cb.like(cb.lower(root.get("code")), pattern)
            );
        };
    }

    public static Specification<CustomerOrder> hasPaymentStatusIn(List<PaymentStatus> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> root.get("paymentStatus").in(statuses);
    }


}
