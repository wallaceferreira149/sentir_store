package dev.arcanus.api_sgcc.modules.ops_logs.specifications;

import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogFilter;
import dev.arcanus.api_sgcc.modules.ops_logs.entities.OperationalLog;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OperationalLogSpecifications implements Specification<OperationalLog> {

    private final OperationalLogFilter filter;

    public OperationalLogSpecifications(OperationalLogFilter filter) {
        this.filter = filter;
    }


    @Override
    public Predicate toPredicate(Root<OperationalLog> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
        List<Predicate> predicates = new ArrayList<>();

        if (filter.getOperatorId() != null) {
            Predicate operatorPredicate = criteriaBuilder.equal(root.get("operator").get("id"), filter.getOperatorId());
            predicates.add(operatorPredicate);
        }

        if (filter.getInstructorId() != null) {
            Predicate instructorPredicate = criteriaBuilder.equal(root.get("instructor").get("id"), filter.getInstructorId());
            predicates.add(instructorPredicate);
        }

        if (filter.getAssistantId() != null) {
            Predicate assistantPredicate = criteriaBuilder.equal(root.get("assistant").get("id"), filter.getAssistantId());
            predicates.add(assistantPredicate);
        }

        if (filter.getLocaleId() != null) {
            Predicate localePredicate = criteriaBuilder.equal(root.get("locale").get("id"), filter.getLocaleId());
            predicates.add(localePredicate);
        }

        if (filter.getInstructionOrderId() != null) {
            Predicate instructionOrderPredicate = criteriaBuilder.equal(root.get("instructionOrder").get("id"), filter.getInstructionOrderId());
            predicates.add(instructionOrderPredicate);
        }

        if (filter.getOpsRoleId() != null) {
            Predicate opsRolePredicate = criteriaBuilder.equal(root.get("opsRole").get("id"), filter.getOpsRoleId());
            predicates.add(opsRolePredicate);
        }

        if (filter.getIsReal() != null) {
            Predicate isRealPredicate = criteriaBuilder.equal(root.get("isReal"), filter.getIsReal());
            predicates.add(isRealPredicate);
        }

        if (filter.getStartDate() != null) {
            Predicate startDatePredicate = criteriaBuilder.greaterThanOrEqualTo(root.get("opslogDate"), filter.getStartDate());
            predicates.add(startDatePredicate);
        }

        if (filter.getEndDate() != null) {
            Predicate endDatePredicate = criteriaBuilder.lessThanOrEqualTo(root.get("opslogDate"), filter.getEndDate());
            predicates.add(endDatePredicate);
        }

        Predicate[] predicateArray = new Predicate[predicates.size()];
        return criteriaBuilder.and(predicateArray);
    }
}
