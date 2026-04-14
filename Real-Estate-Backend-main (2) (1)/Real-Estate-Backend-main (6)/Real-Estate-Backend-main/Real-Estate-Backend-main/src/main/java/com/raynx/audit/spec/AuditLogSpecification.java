package com.raynx.audit.spec;

import com.raynx.audit.entity.AuditLog;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class AuditLogSpecification {

    public static Specification<AuditLog> filter(
            String userEmail,
            String action,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            if (userEmail != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("performedBy"), userEmail));
            }

            if (action != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("action"), action));
            }

            if (startDate != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            return predicates;
        };
    }
}